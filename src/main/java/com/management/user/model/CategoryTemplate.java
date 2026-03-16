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
@Table(name = "category_templates", schema = "public",
        uniqueConstraints = {
                @UniqueConstraint(name = "category_templates_template_code_version_locale_code_key",
                        columnNames = {"template_code","version","locale","code"})
        },
        indexes = {
                @Index(name = "idx_category_templates_kind", columnList = "kind"),
                @Index(name = "idx_category_templates_parent", columnList = "parent_code")
        })
@Check(constraints = "kind in ('expense','income','transfer')")
public class CategoryTemplate {

    @Id
    @GeneratedValue(generator = "uuid2")
    @GenericGenerator(name = "uuid2", strategy = "org.hibernate.id.UUIDGenerator")
    private UUID id;

    @Column(name = "template_code", nullable = false, length = 255)
    private String templateCode = "vn_basic";

    @Column(nullable = false)
    private Integer version = 1;

    @Column(nullable = false, length = 255)
    private String locale = "vi-VN";

    @Column(nullable = false, length = 255)
    private String code;

    @Column(nullable = false, length = 255)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 255)
    private CategoryKind kind;

    @Column(name = "parent_code", length = 255)
    private String parentCode;

    @Column(length = 255)
    private String icon;

    @Column(length = 255)
    private String color;

    @Column(name = "jar_code", length = 255)
    private String jarCode;

    @Column(columnDefinition = "text")
    private String description;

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
        if (version == null) version = 1;
        if (locale == null) locale = "vi-VN";
        if (templateCode == null) templateCode = "vn_basic";
    }

    @PreUpdate
    protected void onUpdate() { updatedAt = TimeZoneUtil.nowVietnam(); }
}
