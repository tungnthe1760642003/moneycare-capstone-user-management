package com.management.user.controller;

import com.management.user.dto.ApiResponse;
import com.management.user.service.BotProfileService;
import com.management.user.service.SeedDefaultsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/internal/users")
public class SeedDefaultsController {

    private final SeedDefaultsService seedService;
    private final BotProfileService service;

    @PostMapping("/{userId}/seed-defaults")
    public ResponseEntity<ApiResponse<Map<String, Object>>> seedDefaults(
            @PathVariable UUID userId,
            @RequestParam(defaultValue = "vi-VN") String locale,
            @RequestParam(required = false) Integer version
    ) {
        service.ensureDefaultProfile(userId);
        var data = seedService.seedForUser(userId, locale, version);

        return ResponseEntity.ok(ApiResponse.success("Seed default success", data));
    }
}
