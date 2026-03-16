package com.management.user.service;

import com.auth0.jwt.interfaces.DecodedJWT;
import com.management.user.Utils.CommonConstants;
import com.management.user.Utils.CookieUtil;
import com.management.user.dto.UpdateUserRequest;
import com.management.user.dto.UserSummaryDto;
import com.management.user.exception.UsernameTakenException;
import com.management.user.model.*;
import com.management.user.repository.UserRepository;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdminUserServiceImpl implements AdminUserService {

    private final UserRepository userRepository;
    private final TokenService tokenService;

    @Override
    public Page<UserSummaryDto> listUsers(
            HttpServletRequest request,
            int page,
            int size,
            String q,
            String sort,
            String dir
    ) {
        ensureAdmin(request);

        if (!(size == 5 || size == 10 || size == 25 || size == 50)) {
            size = 5;
        }

        String sortField = mapSortField(sort);
        Sort.Direction direction = "desc".equalsIgnoreCase(dir)
                ? Sort.Direction.DESC
                : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortField));

        // 1. luôn loại user có status = deleted
        Specification<User> notDeletedSpec = (root, query, cb) ->
                cb.notEqual(cb.lower(root.get("status")), "deleted");

        // 2. spec tìm kiếm (username, firstName, lastName, status)
        Specification<User> searchSpec = buildSearchSpec(q);

        // 3. spec loại user có role ADMIN
        Specification<User> excludeAdminSpec = buildExcludeAdminSpec();

        // GHÉP: NOT deleted AND search AND NOT admin
        Specification<User> spec = notDeletedSpec
                .and(searchSpec)
                .and(excludeAdminSpec);


        Page<User> userPage = userRepository.findAll(spec, pageable);

        List<UserSummaryDto> content = userPage.getContent().stream()
                .map(this::toSummary)
                .collect(Collectors.toList());

        return new PageImpl<>(content, pageable, userPage.getTotalElements());
    }

    @Override
    public UserSummaryDto updateUser(HttpServletRequest request, UUID id, UpdateUserRequest payload) {
        ensureAdmin(request);

        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        if (payload.getFirstName() != null) user.setFirstName(payload.getFirstName());
        if (payload.getLastName() != null)  user.setLastName(payload.getLastName());
        if (payload.getAvatarUrl() != null) user.setAvatarUrl(payload.getAvatarUrl());
        if (payload.getStatus() != null)    user.setStatus(payload.getStatus());

        userRepository.save(user);
        return toSummary(user);
    }

    @Override
    public UserSummaryDto blockUser(HttpServletRequest request, UUID id) {
        ensureAdmin(request);

        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        if ("blocked".equalsIgnoreCase(user.getStatus())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "User already blocked");
        }

        user.setStatus("blocked");
        userRepository.save(user);
        log.info("User {} has been blocked by admin", user.getUsername());
        return toSummary(user);
    }

    @Override
    public UserSummaryDto unblockUser(HttpServletRequest request, UUID id) {
        ensureAdmin(request);

        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        if ("active".equalsIgnoreCase(user.getStatus())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "User already active");
        }

        user.setStatus("active");
        userRepository.save(user);
        log.info("User {} has been unblocked by admin", user.getUsername());
        return toSummary(user);
    }

    // ================= Helpers =================

    private UserSummaryDto toSummary(User u) {
        return UserSummaryDto.builder()
                .id(u.getId())
                .username(u.getUsername())
                .firstName(u.getFirstName())
                .lastName(u.getLastName())
                .avatarUrl(u.getAvatarUrl())
                .status(u.getStatus())
                .role(null) // nếu sau này bạn muốn show role thì map thêm
                .build();
    }

    /** Map sort param từ FE sang field của entity User */
    private String mapSortField(String sort) {
        if (sort == null) return "createdAt";
        switch (sort) {
            case "username":
                return "username";
            case "firstName":
                return "firstName";
            case "lastName":
                return "lastName";
            case "status":
                return "status";
            case "createdAt":
                return "createdAt";
            // 'role' không có cột, fallback
            default:
                return "createdAt";
        }
    }

    /** Tìm kiếm nhiều trường kết hợp: username, firstName, lastName, status */
    private Specification<User> buildSearchSpec(String q) {
        return (root, query, cb) -> {
            if (q == null || q.isBlank()) {
                return cb.conjunction();
            }
            String like = "%" + q.trim().toLowerCase() + "%";
            List<Predicate> predicates = new ArrayList<>();

            predicates.add(cb.like(cb.lower(root.get("username")), like));
            predicates.add(cb.like(cb.lower(root.get("firstName")), like));
            predicates.add(cb.like(cb.lower(root.get("lastName")), like));
            predicates.add(cb.like(cb.lower(root.get("status")), like));

            return cb.or(predicates.toArray(new Predicate[0]));
        };
    }

    /**
     * Spec loại bỏ tất cả user có role = ADMIN.
     * Dùng subquery:
     *  - subquery chọn ra userId có role admin
     *  - ngoài cùng: WHERE user.id NOT IN (subquery)
     */
    private Specification<User> buildExcludeAdminSpec() {
        return (root, query, cb) -> {
            query.distinct(true);

            // Subquery: lấy userId có role ADMIN
            Subquery<UUID> sub = query.subquery(UUID.class);
            Root<UserRole> urRoot = sub.from(UserRole.class);
            Join<UserRole, User> userJoin = urRoot.join("user");
            Join<UserRole, Role> roleJoin = urRoot.join("role");

            Predicate isAdminRole = cb.equal(cb.lower(roleJoin.get("code")), "admin");

            sub.select(userJoin.get("id")).where(isAdminRole);

            // user.id NOT IN (subquery)
            return cb.not(root.get("id").in(sub));
        };
    }


    private void ensureAdmin(HttpServletRequest request) {
        Object flag = request.getAttribute("isAdmin");
        log.info("isAdmin attr = {}", request.getAttribute("isAdmin"));

        if (flag instanceof Boolean && (Boolean) flag) {
            return;
        }
        throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Admin only");
    }

}
