package com.management.user.service.impl;

import com.management.user.dto.AiPromptDto;
import com.management.user.dto.AiPromptUpdateRequest;
import com.management.user.model.AiPrompt;
import com.management.user.repository.AiPromptRepository;
import com.management.user.service.AiPromptAdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AiPromptAdminServiceImpl implements AiPromptAdminService {

    private final AiPromptRepository aiPromptRepository;

    @Override
    @Transactional(readOnly = true)
    public List<AiPromptDto> getAllPrompts(boolean activeOnly) {
        List<AiPrompt> prompts = activeOnly
                ? aiPromptRepository.findActivePromptsWithIntent()
                : aiPromptRepository.findAllPromptsWithIntent();

        return prompts.stream().map(this::toDto).toList();
    }


    @Override
    @Transactional
    public AiPromptDto updatePrompt(UUID id, AiPromptUpdateRequest request) {
        AiPrompt p = aiPromptRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Prompt not found"));

        if (request.getIntentCode() != null) p.setIntentCode(request.getIntentCode());
        if (request.getKind() != null) p.setKind(request.getKind());
        if (request.getSystemPrompt() != null) p.setSystemPrompt(request.getSystemPrompt());
        if (request.getUserTemplate() != null) p.setUserTemplate(request.getUserTemplate());
        if (request.getModel() != null) p.setModel(request.getModel());
        if (request.getTemperature() != null) p.setTemperature(request.getTemperature());
        if (request.getTopP() != null) p.setTopP(request.getTopP());
        if (request.getActive() != null) p.setActive(request.getActive());

        p = aiPromptRepository.save(p);
        return toDto(p);
    }

    private AiPromptDto toDto(AiPrompt p) {
        String intentName = (p.getIntent() != null) ? p.getIntent().getName() : null;

        return AiPromptDto.builder()
                .id(p.getId())
                .code(p.getCode())
                .intentCode(p.getIntentCode())
                .intentName(intentName)       // 👈 thêm field này trong DTO
                .kind(p.getKind())
                .systemPrompt(p.getSystemPrompt())
                .userTemplate(p.getUserTemplate())
                .model(p.getModel())
                .temperature(p.getTemperature())
                .topP(p.getTopP())
                .active(p.getActive())
                .build();
    }

}
