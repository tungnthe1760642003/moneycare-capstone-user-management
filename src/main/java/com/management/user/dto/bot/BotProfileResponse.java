package com.management.user.dto.bot;

import lombok.*;

import java.util.UUID;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class BotProfileResponse {
    private UUID id;
    private String botName;
    private String roleId;
    private String tonesCode;
    private String pronounBotUser;
    private String pronounUserBot;
    private String language;
    private Boolean isActive;
}
