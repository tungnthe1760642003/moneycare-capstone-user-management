package com.management.user.dto.dashboard;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TimeSeriesPointDto {
    private LocalDate date;
    private BigDecimal value;
}
