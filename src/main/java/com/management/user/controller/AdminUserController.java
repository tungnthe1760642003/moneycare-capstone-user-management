package com.management.user.controller;

import com.management.user.dto.UpdateUserRequest;
import com.management.user.dto.UserSummaryDto;
import com.management.user.service.AdminUserService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/admin/users")
@RequiredArgsConstructor
public class AdminUserController {

    private final AdminUserService adminUserService;

    @GetMapping
    public ResponseEntity<Page<UserSummaryDto>> listUsers(
            HttpServletRequest request,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "5") int size,
            @RequestParam(value = "q", required = false) String q,
            @RequestParam(value = "sort", required = false) String sort,
            @RequestParam(value = "dir", required = false) String dir
    ) {
        Page<UserSummaryDto> result = adminUserService.listUsers(request, page, size, q, sort, dir);
        return ResponseEntity.ok(result);
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserSummaryDto> updateUser(
            HttpServletRequest request,
            @PathVariable("id") UUID id,
            @RequestBody UpdateUserRequest payload
    ) {
        return ResponseEntity.ok(adminUserService.updateUser(request, id, payload));
    }

    @PostMapping("/{id}/block")
    public ResponseEntity<UserSummaryDto> blockUser(
            HttpServletRequest request,
            @PathVariable("id") UUID id
    ) {
        return ResponseEntity.ok(adminUserService.blockUser(request, id));
    }

    @PostMapping("/{id}/unblock")
    public ResponseEntity<UserSummaryDto> unblockUser(
            HttpServletRequest request,
            @PathVariable("id") UUID id
    ) {
        return ResponseEntity.ok(adminUserService.unblockUser(request, id));
    }
}
