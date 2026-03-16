// com.management.user.model.BotTone.java
package com.management.user.model;

import com.management.user.Utils.TimeZoneUtil;
import jakarta.persistence.*;
import lombok.*;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "bot_tones", schema = "public",
        uniqueConstraints = @UniqueConstraint(name="bot_tones_code_key", columnNames = "tones_code"))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class BotTone {
    @Id
    @GeneratedValue
    private UUID id;

    @Column(name = "tones_code", nullable = false, columnDefinition = "text")
    private String tonesCode;

    @Column(name = "name", nullable = false, columnDefinition = "text")
    private String name;

    @Column(name = "description", columnDefinition = "text")
    private String description;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    @PrePersist
    void prePersist() {
        var now = TimeZoneUtil.nowVietnam();
        if (createdAt == null) createdAt = now;
        if (updatedAt == null) updatedAt = now;
        if (isActive == null) isActive = true;
    }
    @PreUpdate
    void preUpdate() { updatedAt = TimeZoneUtil.nowVietnam(); }
}
