package com.management.user.dto.dashboard;


import lombok.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransactionItemDto {
    private UUID id;
    private String type;
    private OffsetDateTime occurredAt;
    private String note;
    private BigDecimal amount;
    private String currency;
    private UUID categoryId;
    private String categoryName;
    private String categoryIcon;
    private String categoryColor;
    
    // Để FE biết transaction này từ guest (cần lấy category từ guest's entity_categories)
    private UUID ownerGuestId;
}
