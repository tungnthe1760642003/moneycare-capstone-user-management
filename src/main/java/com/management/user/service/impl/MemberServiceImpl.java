package com.management.user.service.impl;

import com.management.user.Utils.TimeZoneUtil;
import com.management.user.dto.MemberDto;
import com.management.user.dto.MemberRequest;
import com.management.user.exception.ValidationException;
import com.management.user.model.Member;
import com.management.user.repository.MemberRepository;
import com.management.user.service.MemberService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MemberServiceImpl implements MemberService {

    private final MemberRepository memberRepository;

    /**
     * Validate birthDate không được lớn hơn ngày hiện tại (Vietnam timezone)
     */
    private void validateBirthDate(LocalDate birthDate) {
        if (birthDate != null && birthDate.isAfter(TimeZoneUtil.todayVietnam())) {
            throw new ValidationException(
                    "birthDate",
                    "Ngày sinh không thể lớn hơn ngày hiện tại",
                    "INVALID_BIRTH_DATE"
            );
        }
    }

    /**
     * Validate các trường bắt buộc của Member:
     * - displayName, relation, birthDate không được trống
     * - birthDate không được ở tương lai
     */
    private void validateMemberRequiredFields(MemberRequest request) {
        if (request == null) {
            throw new ValidationException(
                    null,
                    "Dữ liệu thành viên không hợp lệ",
                    "INVALID_MEMBER"
            );
        }

        String displayName = request.getDisplayName();
        if (displayName == null || displayName.trim().isEmpty()) {
            throw new ValidationException(
                    "displayName",
                    "Tên hiển thị không được để trống",
                    "REQUIRED_MEMBER_DISPLAY_NAME"
            );
        }

        String relation = request.getRelation();
        if (relation == null || relation.trim().isEmpty()) {
            throw new ValidationException(
                    "relation",
                    "Quan hệ không được để trống",
                    "REQUIRED_MEMBER_RELATION"
            );
        }

        LocalDate birthDate = request.getBirthDate();
        if (birthDate == null) {
            throw new ValidationException(
                    "birthDate",
                    "Ngày sinh không được để trống",
                    "REQUIRED_MEMBER_BIRTH_DATE"
            );
        }

        // kiểm tra ngày sinh không được lớn hơn ngày hiện tại
        validateBirthDate(birthDate);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MemberDto> getMembersForOwner(UUID userId, UUID guestId, boolean activeOnly) {
        List<Member> list;
        if (userId != null) {
            list = activeOnly
                    ? memberRepository.findByUserIdAndActiveTrue(userId)
                    : memberRepository.findByUserId(userId);
        } else if (guestId != null) {
            list = activeOnly
                    ? memberRepository.findByGuestIdAndActiveTrue(guestId)
                    : memberRepository.findByGuestId(guestId);
        } else {
            throw new IllegalStateException("Missing owner (userId or guestId)");
        }
        return list.stream().map(this::toDto).toList();
    }

    @Override
    @Transactional
    public MemberDto createMemberForOwner(UUID userId, UUID guestId, MemberRequest request) {
        if (userId == null && guestId == null) {
            throw new IllegalStateException("Missing owner (userId or guestId)");
        }

        // Validate các trường bắt buộc + ngày sinh hợp lệ
        validateMemberRequiredFields(request);

        LocalDate birthDate = request.getBirthDate();
        // Map birthDate an toàn, tránh null.atStartOfDay()
        var birthDateOffset = (birthDate != null)
                ? TimeZoneUtil.startOfDayVietnam(birthDate)
                : null;

        Member m = Member.builder()
                .userId(userId)
                .guestId(guestId)
                .displayName(request.getDisplayName().trim())
                .relation(request.getRelation().trim())
                .birthDate(birthDateOffset)
                .note(request.getNote())
                .active(true)
                .build();

        m = memberRepository.save(m);
        return toDto(m);
    }

    @Override
    @Transactional
    public MemberDto updateMember(UUID memberId, UUID userId, UUID guestId, MemberRequest request) {
        if (userId == null && guestId == null) {
            throw new IllegalStateException("Missing owner (userId or guestId)");
        }

        Member m;
        if (userId != null) {
            m = memberRepository.findByMemberIdAndUserId(memberId, userId)
                    .orElseThrow(() -> new IllegalArgumentException("Member not found for user"));
        } else {
            m = memberRepository.findByMemberIdAndGuestId(memberId, guestId)
                    .orElseThrow(() -> new IllegalArgumentException("Member not found for guest"));
        }

        if (request.getDisplayName() != null) {
            String displayName = request.getDisplayName().trim();
            if (displayName.isEmpty()) {
                throw new ValidationException(
                        "displayName",
                        "Tên hiển thị không được để trống",
                        "REQUIRED_MEMBER_DISPLAY_NAME"
                );
            }
            m.setDisplayName(displayName);
        }

        if (request.getRelation() != null) {
            String relation = request.getRelation().trim();
            if (relation.isEmpty()) {
                throw new ValidationException(
                        "relation",
                        "Quan hệ không được để trống",
                        "REQUIRED_MEMBER_RELATION"
                );
            }
            m.setRelation(relation);
        }

        if (request.getBirthDate() != null) {
            // Validate không ở tương lai
            validateBirthDate(request.getBirthDate());
            // Map an toàn (request.getBirthDate() đã chắc chắn != null)
            m.setBirthDate(
                    TimeZoneUtil.startOfDayVietnam(request.getBirthDate())
            );
        }

        if (request.getNote() != null) {
            m.setNote(request.getNote());
        }
        if (request.getActive() != null) {
            m.setActive(request.getActive());
        }

        m = memberRepository.save(m);
        return toDto(m);
    }

    @Override
    @Transactional
    public void softDeleteMember(UUID memberId, UUID userId, UUID guestId) {
        if (userId == null && guestId == null) {
            throw new IllegalStateException("Missing owner (userId or guestId)");
        }

        Member m;
        if (userId != null) {
            m = memberRepository.findByMemberIdAndUserId(memberId, userId)
                    .orElseThrow(() -> new IllegalArgumentException("Member not found for user"));
        } else {
            m = memberRepository.findByMemberIdAndGuestId(memberId, guestId)
                    .orElseThrow(() -> new IllegalArgumentException("Member not found for guest"));
        }

        memberRepository.delete(m);
    }

    private MemberDto toDto(Member m) {
        return MemberDto.builder()
                .memberId(m.getMemberId())
                .displayName(m.getDisplayName())
                .relation(m.getRelation())
                .birthDate(m.getBirthDate().toLocalDate())
                .active(m.isActive())
                .note(m.getNote())
                .build();
    }
}
