package com.management.user.dto.bot;

import lombok.*;

import java.util.List;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class BotProfileSetupDTO {
    private String avatarUrl;              // từ bảng users (nếu có), null nếu trống
    private String displayName;            // từ users, null nếu trống
    private String username;               // từ users, null nếu trống
    private String defaultGender;

    private String defaultBotName;         // "Trợ lý MoneyCare"
    private String defaultRoleId;          // "assistant"
    private String defaultToneCode;        // "POLITE"
    private String defaultPronounBotUser;  // "Bạn"
    private String defaultPronounUserBot;  // "Bạn"

    private List<RoleOption> roleOptions;  // dữ liệu từ bot_roles
    private List<ToneOption> toneOptions;  // dữ liệu từ bot_tones

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class RoleOption { private String roleId; private String roleName; }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class ToneOption { private String code; private String name; private String description; }
}
