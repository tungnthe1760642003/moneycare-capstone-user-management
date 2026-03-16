package com.management.user.dto;

import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MemberDto {

    private UUID memberId;
    private String displayName;
    private String relation;
    private LocalDate birthDate;
    private boolean active;
    private String note;
}
