package com.management.user.service;

import com.management.user.dto.bot.BotProfileResponse;
import com.management.user.dto.bot.BotProfileSetupDTO;
import com.management.user.dto.bot.BotProfileUpsertRequest;

import java.util.UUID;

public interface BotProfileService {
    BotProfileSetupDTO getSetupData(UUID userId);
    BotProfileResponse upsertProfile(UUID userId, BotProfileUpsertRequest req);
    BotProfileResponse ensureDefaultProfile(UUID userId); // tạo mặc định 1 record khi người dùng "Bỏ qua"
}
