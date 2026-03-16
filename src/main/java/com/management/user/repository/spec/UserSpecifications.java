package com.management.user.repository.spec;

import com.management.user.model.User;
import org.springframework.data.jpa.domain.Specification;

public class UserSpecifications {

    /**
     * Tìm kiếm theo nhiều trường: username, firstName, lastName, status
     */
    public static Specification<User> search(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return null;
        }
        String like = "%" + keyword.trim().toLowerCase() + "%";

        return (root, query, cb) -> cb.or(
                cb.like(cb.lower(root.get("username")), like),
                cb.like(cb.lower(root.get("firstName")), like),
                cb.like(cb.lower(root.get("lastName")), like),
                cb.like(cb.lower(root.get("status")), like)
                // nếu sau này bạn có field "role" trong User, thêm vào đây
        );
    }
}
