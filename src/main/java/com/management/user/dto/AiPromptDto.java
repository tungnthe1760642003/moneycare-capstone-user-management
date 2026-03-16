package com.management.user.dto;

import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AiPromptDto {
    private UUID id;
    private String code;
    private String intentCode;
    private String intentName;
    private String kind;
    private String systemPrompt;
    private String userTemplate;
    private String model;
    private BigDecimal temperature;
    private BigDecimal topP;
    private Boolean active;
}
