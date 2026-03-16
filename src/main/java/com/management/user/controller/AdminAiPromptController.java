package com.management.user.controller;

import com.management.user.dto.AiPromptDto;
import com.management.user.dto.AiPromptUpdateRequest;
import com.management.user.service.AiPromptAdminService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

import static org.springframework.http.HttpStatus.FORBIDDEN;

@RestController
@RequestMapping("/api/admin/prompts")
@RequiredArgsConstructor
public class AdminAiPromptController {

    private final AiPromptAdminService aiPromptAdminService;

    private void ensureAdmin(HttpServletRequest request) {
        Boolean isAdmin = (Boolean) request.getAttribute("isAdmin");
        if (isAdmin == null || !isAdmin) {
            throw new ResponseStatusException(FORBIDDEN, "Admin only");
        }
    }

    @GetMapping
    public ResponseEntity<List<AiPromptDto>> getAllPrompts(
            @RequestParam(name = "activeOnly", defaultValue = "false") boolean activeOnly,
            HttpServletRequest request
    ) {
        ensureAdmin(request);
        List<AiPromptDto> list = aiPromptAdminService.getAllPrompts(activeOnly);
        return ResponseEntity.ok(list);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AiPromptDto> updatePrompt(
            @PathVariable("id") UUID id,
            @RequestBody AiPromptUpdateRequest body,
            HttpServletRequest request
    ) {
        ensureAdmin(request);
        AiPromptDto dto = aiPromptAdminService.updatePrompt(id, body);
        return ResponseEntity.ok(dto);
    }
}
