package com.management.user.model;

import com.management.user.Utils.TimeZoneUtil;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "ai_prompts", schema = "public")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AiPrompt {

    @Id
    @Column(name = "id")
    private UUID id;

    @Column(name = "code", nullable = false)
    private String code;

    @Column(name = "intent_code", nullable = false)
    private String intentCode;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "intent_code",
            referencedColumnName = "code",
            insertable = false,
            updatable = false
    )
    private AiIntent intent;


    @Column(name = "kind", nullable = false)
    private String kind;

    @Column(name = "system_prompt", nullable = false)
    private String systemPrompt;

    @Column(name = "user_template", nullable = false)
    private String userTemplate;

    @Column(name = "model")
    private String model;

    @Column(name = "temperature")
    private BigDecimal temperature;

    @Column(name = "top_p")
    private BigDecimal topP;

    @Column(name = "is_active")
    private Boolean active;

    @Column(name = "created_at")
    private OffsetDateTime createdAt;

    @Column(name = "updated_at")
    private OffsetDateTime updatedAt;

    @PrePersist
    public void prePersist() {
        if (id == null) {
            id = UUID.randomUUID();
        }
        OffsetDateTime now = TimeZoneUtil.nowVietnam();
        this.createdAt = now;
        this.updatedAt = now;
        if (active == null) {
            active = Boolean.TRUE;
        }
        if (model == null) {
            model = "gpt-4o-mini";
        }
        if (temperature == null) {
            temperature = new BigDecimal("0.20");
        }
        if (topP == null) {
            topP = new BigDecimal("1.00");
        }
    }

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = TimeZoneUtil.nowVietnam();
    }
}
