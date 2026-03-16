// com.management.user.dto.bot.BotProfileUpsertRequest.java
package com.management.user.dto.bot;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class BotProfileUpsertRequest {

    // Thông tin người dùng có thể sửa
    private String avatarUrl;
    private String displayName;  // full name (ghép vào first_name, last_name)
    private String username;
    private String gender;

    // Thông tin Bot
    @NotBlank
    @Size(max = 255)
    private String botName;

    @NotBlank
    private String roleId;

    @NotBlank
    private String tonesCode;

    @NotBlank
    @Size(max = 255)
    private String pronounBotUser;

    @NotBlank
    @Size(max = 255)
    private String pronounUserBot;

    private String language;
    private String voice;
}
