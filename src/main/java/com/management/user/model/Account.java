package com.management.user.model;

import com.management.user.Utils.TimeZoneUtil;
import jakarta.persistence.*;
import lombok.*;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "accounts", schema = "transactions")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Account {

    @Id
    @GeneratedValue
    @Column(columnDefinition = "uuid")
    private UUID id;

    @Column(name = "owner_user_id")
    private UUID ownerUserId;
    
    @Column(name = "owner_guest_id")
    private UUID ownerGuestId;

    @Column(name = "owner_household_id")
    private UUID ownerHouseholdId;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "type", nullable = false)
    private String type; // 'wallet', 'bank', ...

    @Column(name = "currency", nullable = false)
    private String currency; // 'VND', 'USD', ...

    @Column(name = "balance_minor", nullable = false)
    private Long balanceMinor;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) createdAt = TimeZoneUtil.nowVietnam();
        if (updatedAt == null) updatedAt = createdAt;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = TimeZoneUtil.nowVietnam();
    }
}
