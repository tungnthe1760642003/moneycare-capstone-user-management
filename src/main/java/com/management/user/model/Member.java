package com.management.user.model;

import com.management.user.Utils.TimeZoneUtil;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "members", schema = "public")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Member {

    @Id
    @Column(name = "member_id")
    private UUID memberId;

    @Column(name = "user_id")
    private UUID userId;

    @Column(name = "guest_id")
    private UUID guestId;

    @Column(name = "display_name")
    private String displayName;

    @Column(name = "relation")
    private String relation;

    @Column(name = "birth_date")
    private OffsetDateTime birthDate;

    @Column(name = "is_active", nullable = false)
    private boolean active = true;

    @Column(name = "note")
    private String note;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    @PrePersist
    public void prePersist() {
        if (memberId == null) {
            memberId = UUID.randomUUID();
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
