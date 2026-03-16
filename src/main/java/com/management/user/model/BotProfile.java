// com.management.user.model.BotProfile.java
package com.management.user.model;

import com.management.user.Utils.TimeZoneUtil;
import jakarta.persistence.*;
import lombok.*;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "bot_profiles", schema = "public"
//   , indexes = { @Index(name="idx_bot_profiles_owner_user", columnList = "owner_user_id") }
//  ^-- BỎ index trong entity để tránh Hibernate create index nếu ai bật update
)
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class BotProfile {
    @Id @GeneratedValue
    private UUID id;

    @Column(name = "owner_user_id")
    private UUID ownerUserId;

    @Column(name = "owner_guest_id")
    private UUID ownerGuestId;

    @Column(name = "owner_household_id")
    private UUID ownerHouseholdId;

    @Column(name = "bot_name", nullable = false, length = 255)
    private String botName;

    @Column(name = "role", length = 255)
    private String role;

    @Column(name = "language", length = 255)
    private String language = "vi";

    @Column(name = "voice", length = 255)
    private String voice;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    @Column(name = "tones_code", length = 255) // DB: varchar(255)
    private String tonesCode;

    @Column(name = "pronoun_bot_user", length = 255) // DB not null default 0
    private String pronounBotUser;

    @Column(name = "pronoun_user_bot", length = 255) // DB not null default 0
    private String pronounUserBot;

    @Column(name = "role_id", columnDefinition = "text") // DB: text
    private String roleId;

    @PrePersist
    void prePersist() {
        var now = TimeZoneUtil.nowVietnam();
        if (createdAt == null) createdAt = now;
        if (updatedAt == null) updatedAt = now;
        if (isActive == null) isActive = true;
        if (language == null) language = "vi";
    }
    @PreUpdate
    void preUpdate() { updatedAt = TimeZoneUtil.nowVietnam(); }
}
