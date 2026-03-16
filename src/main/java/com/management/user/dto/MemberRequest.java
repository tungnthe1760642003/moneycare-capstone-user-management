package com.management.user.dto;

import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MemberRequest {
    private String displayName;
    private String relation;
    private LocalDate birthDate;
    private Boolean active;
    private String note;
}
