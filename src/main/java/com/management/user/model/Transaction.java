package com.management.user.model;

import com.management.user.Utils.TimeZoneUtil;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "transactions", schema = "transactions")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Transaction {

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

    // PostgreSQL enum → dùng converter
    @Column(name = "type", nullable = false)
    @Convert(converter = TxnTypeConverter.class)
    private TxnType type;

    @Column(name = "occurred_at", nullable = false)
    private OffsetDateTime occurredAt;

    @Column(name = "currency", nullable = false)
    private String currency;

    @Column(name = "amount_minor", nullable = false, precision = 12, scale = 2)
    private BigDecimal amountMinor;

    @Column(name = "category_id")
    private UUID categoryId;

    @Column(name = "account_id")
    private UUID accountId;

    @Column(name = "account_id_to")
    private UUID accountIdTo;

    @Column(name = "note")
    private String note;

    @Column(name = "extra", columnDefinition = "jsonb")
    private String extra;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    @Column(name = "member_id")
    private UUID memberId;

    @Column(name = "message_id")
    private UUID messageId;

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) createdAt = TimeZoneUtil.nowVietnam();
        if (updatedAt == null) updatedAt = createdAt;
        if (occurredAt == null) occurredAt = TimeZoneUtil.nowVietnam();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = TimeZoneUtil.nowVietnam();
    }
}
