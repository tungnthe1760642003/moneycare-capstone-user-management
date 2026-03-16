package com.management.user.service;

import com.management.user.dto.UpdateUserRequest;
import com.management.user.dto.UserSummaryDto;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.data.domain.Page;

import java.util.UUID;

public interface AdminUserService {

    Page<UserSummaryDto> listUsers(
            HttpServletRequest request,
            int page,
            int size,
            String q,
            String sort,
            String dir
    );

    UserSummaryDto updateUser(
            HttpServletRequest request,
            UUID id,
            UpdateUserRequest payload
    );

    UserSummaryDto blockUser(HttpServletRequest request, UUID id);

    UserSummaryDto unblockUser(HttpServletRequest request, UUID id);
}
