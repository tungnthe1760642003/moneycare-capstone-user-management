package com.management.user.model;

import lombok.*;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DateRange {
    private LocalDate startDate; // inclusive
    private LocalDate endDate;   // inclusive
}
