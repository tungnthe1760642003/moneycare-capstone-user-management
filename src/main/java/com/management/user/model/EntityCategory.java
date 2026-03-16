package com.management.user.model;

import com.management.user.Utils.TimeZoneUtil;
import jakarta.persistence.*;
import lombok.*;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "entity_categories", schema = "public")  // 👈 THÊM schema = "public"
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EntityCategory {

    @Id
    @Column(name = "category_id")
    private UUID categoryId;

    @Column(name = "owner_user_id")
    private UUID ownerUserId;

    @Column(name = "owner_guest_id")
    private UUID ownerGuestId;

    @Column(name = "owner_household_id")
    private UUID ownerHouseholdId;

    @Column(name = "code")
    private String code;

    @Column(name = "name", nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "kind", nullable = false, length = 255)
    private CategoryKind kind;

    @Column(name = "parent_id")
    private UUID parentId;

    @Column(name = "icon")
    private String icon;

    @Column(name = "color")
    private String color;

    @Column(name = "description")
    private String description;

    @Column(name = "jar_id")
    private UUID jarId;

    @Column(name = "is_active", nullable = false)
    private boolean active = true;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    @Column(name = "jar_code")
    private String jarCode;

    @Column(name = "parent_code")
    private String parentCode;

    @PrePersist
    public void prePersist() {
        if (categoryId == null) {
            categoryId = UUID.randomUUID();
        }
        OffsetDateTime now = TimeZoneUtil.nowVietnam();
        this.createdAt = now;
        this.updatedAt = now;
        if (!active) {
            active = true;
        }
    }

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = TimeZoneUtil.nowVietnam();
    }
}
