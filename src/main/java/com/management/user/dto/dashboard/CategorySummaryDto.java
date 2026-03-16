package com.management.user.dto.dashboard;

import lombok.*;
import java.math.BigDecimal;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CategorySummaryDto {
    private UUID categoryId;
    private String categoryCode;  // Thêm code để group chính xác khi merge guest data
    private String categoryName;
    private String icon;
    private String color;
    private BigDecimal totalAmount;
}
