package com.management.user.dto.dashboard;


import lombok.*;
import java.math.BigDecimal;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BudgetUsageDto {
    private UUID budgetId;
    private String name;
    private BigDecimal limitAmount;
    private BigDecimal spentAmount;
    private double usagePercent;
}
