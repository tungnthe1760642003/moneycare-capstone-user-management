package com.management.user.model;

import com.management.user.Utils.TimeZoneUtil;
import lombok.*;
import org.hibernate.annotations.Check;
import org.hibernate.annotations.GenericGenerator;

import jakarta.persistence.*;
import java.time.OffsetDateTime;
import java.util.UUID;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
@Entity
@Table(name = "entity_jars", schema = "public",
        uniqueConstraints = {
                @UniqueConstraint(name = "entity_jars_owner_user_id_code_key", columnNames = {"owner_user_id","code"}),
                @UniqueConstraint(name = "entity_jars_owner_guest_id_code_key", columnNames = {"owner_guest_id","code"}),
                @UniqueConstraint(name = "entity_jars_owner_household_id_code_key", columnNames = {"owner_household_id","code"})
        },
        indexes = {
                @Index(name = "idx_entity_jars_owner_user", columnList = "owner_user_id"),
                @Index(name = "idx_entity_jars_owner_guest", columnList = "owner_guest_id"),
                @Index(name = "idx_entity_jars_owner_household", columnList = "owner_household_id")
        })
@Check(constraints = "pct_bp >= 0 AND pct_bp <= 10000")
@Check(constraints = "((owner_user_id IS NOT NULL)::int + (owner_guest_id IS NOT NULL)::int + (owner_household_id IS NOT NULL)::int) = 1")
public class EntityJar {

    @Id
    @GeneratedValue(generator = "uuid2")
    @GenericGenerator(name = "uuid2", strategy = "org.hibernate.id.UUIDGenerator")
    private UUID id;

    @Column(name = "owner_user_id")
    private UUID ownerUserId;

    @Column(name = "owner_guest_id")
    private UUID ownerGuestId;

    @Column(name = "owner_household_id")
    private UUID ownerHouseholdId;

    @Column(nullable = false, length = 255)
    private String code;

    @Column(nullable = false, length = 255)
    private String name;

    @Column(columnDefinition = "text")
    private String description;

    @Column(length = 255)
    private String icon;

    @Column(length = 255)
    private String color;

    @Column(name = "sort_order", nullable = false)
    private Integer sortOrder = 0;

    @Column(name = "pct_bp", nullable = false)
    private Integer pctBp;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) createdAt = TimeZoneUtil.nowVietnam();
        if (updatedAt == null) updatedAt = createdAt;
        if (isActive == null) isActive = true;
        if (sortOrder == null) sortOrder = 0;
    }

    @PreUpdate
    protected void onUpdate() { updatedAt = TimeZoneUtil.nowVietnam(); }
}
