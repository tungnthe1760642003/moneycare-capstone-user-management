package com.management.user.service;

import com.management.user.dto.AiPromptDto;
import com.management.user.dto.AiPromptUpdateRequest;

import java.util.List;
import java.util.UUID;

public interface AiPromptAdminService {

    List<AiPromptDto> getAllPrompts(boolean activeOnly);

    AiPromptDto updatePrompt(UUID id, AiPromptUpdateRequest request);
}
