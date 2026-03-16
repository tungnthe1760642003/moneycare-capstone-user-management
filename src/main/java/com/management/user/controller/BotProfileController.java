// com.management.user.controller.BotProfileController.java
package com.management.user.controller;

import com.management.user.dto.ApiResponse;
import com.management.user.dto.bot.BotProfileResponse;
import com.management.user.dto.bot.BotProfileSetupDTO;
import com.management.user.dto.bot.BotProfileUpsertRequest;
import com.management.user.service.BotProfileService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/internal/users/{userId}/bot-profile")
public class BotProfileController {

    private final BotProfileService service;

    /** Data cho màn hình “Hoàn tất hồ sơ” */
    @GetMapping("/setup")
    public ResponseEntity<ApiResponse<BotProfileSetupDTO>> getSetup(@PathVariable UUID userId) {
        var data = service.getSetupData(userId);
        return ResponseEntity.ok(ApiResponse.success("OK", data));
    }

    /** Người dùng bấm Lưu & Tiếp tục */
    @PostMapping
    public ResponseEntity<ApiResponse<BotProfileResponse>> upsert(
            @PathVariable UUID userId,
            @Valid @RequestBody BotProfileUpsertRequest req
    ) {
        var data = service.upsertProfile(userId, req);
        return ResponseEntity.ok(ApiResponse.success("Saved", data));
    }


    @PostMapping("/default")
    public ResponseEntity<ApiResponse<BotProfileResponse>> createDefault(@PathVariable UUID userId) {
        var data = service.ensureDefaultProfile(userId);
        return ResponseEntity.ok(ApiResponse.success("Default created", data));
    }
}
