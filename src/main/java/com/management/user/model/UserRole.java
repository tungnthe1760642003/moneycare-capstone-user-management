package com.management.user.model;

import com.management.user.model.User;
import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(
        name = "user_roles", schema = "public",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = {"user_id", "role_id"})
        }
)
public class UserRole {

    @EmbeddedId
    private UserRoleId id = new UserRoleId();

    // Liên kết đến User trong module com.management.user
    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("userId")
    @JoinColumn(name = "user_id", nullable = false)
    private User user;   // <<< BẮT BUỘC ĐỂ JOIN ĐƯỢC >>>

    // Liên kết đến Role
    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("roleId")
    @JoinColumn(name = "role_id", nullable = false)
    private Role role;
}
