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
@Table(name = "jar_template", schema = "public",
        uniqueConstraints = {
                @UniqueConstraint(name = "uq_jar_template_key", columnNames = {"template_code","version","locale","jar_code"})
        },
        indexes = {
                @Index(name = "idx_jar_template_head", columnList = "template_code,version,locale,is_active")
        })
@Check(constraints = "pct_bp >= 0 AND pct_bp <= 10000")
public class JarTemplate {

    @Id
    @GeneratedValue(generator = "uuid2")
    @GenericGenerator(name = "uuid2", strategy = "org.hibernate.id.UUIDGenerator")
    private UUID id;

    @Column(name = "template_code", nullable = false, length = 255)
    private String templateCode;

    @Column(nullable = false)
    private Integer version = 1;

    @Column(nullable = false, length = 255)
    private String locale = "vi-VN";

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @Column(columnDefinition = "text")
    private String notes;

    @Column(name = "jar_code", nullable = false, length = 255)
    private String jarCode;

    @Column(name = "display_name", nullable = false, length = 255)
    private String displayName;

    @Column(name = "pct_bp", nullable = false)
    private Integer pctBp;

    @Column(name = "sort_order", nullable = false)
    private Integer sortOrder = 0;

    @Column(columnDefinition = "text")
    private String description;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    @Column(length = 255)
    private String icon;

    @Column(length = 255)
    private String color;

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) createdAt = TimeZoneUtil.nowVietnam();
        if (isActive == null) isActive = true;
        if (sortOrder == null) sortOrder = 0;
        if (version == null) version = 1;
        if (locale == null) locale = "vi-VN";
    }
}
