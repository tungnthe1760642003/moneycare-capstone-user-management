package com.management.user.dto;

import lombok.*;

import java.util.UUID;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class UserSummaryDto {
    private UUID id;
    private String username;
    private String firstName;
    private String lastName;
    private String avatarUrl;
    private String role;
    private String status;
}
