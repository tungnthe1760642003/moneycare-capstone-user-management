// com.management.user.model.BotRole.java
package com.management.user.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "bot_roles", schema = "public")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class BotRole {
    @Id
    @Column(name = "role_id", nullable = false, columnDefinition = "text")
    private String roleId;

    @Column(name = "role_name", nullable = false, columnDefinition = "text")
    private String roleName;
}

