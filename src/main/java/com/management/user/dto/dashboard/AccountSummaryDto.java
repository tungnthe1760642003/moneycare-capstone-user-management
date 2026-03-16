package com.management.user.dto.dashboard;


import lombok.*;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AccountSummaryDto {
    private UUID id;
    private String name;
    private String type;
    private String currency;
    private Long balanceMinor;
}
