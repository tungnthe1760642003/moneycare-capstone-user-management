package com.management.user.dto;

import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AiPromptUpdateRequest {

    private String intentCode;
    private String kind;
    private String systemPrompt;
    private String userTemplate;
    private String model;
    private BigDecimal temperature;
    private BigDecimal topP;
    private Boolean active;
}
