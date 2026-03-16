package com.management.user.repository;

import com.management.user.model.EntityCategory;
import com.management.user.model.CategoryKind;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface EntityCategoryRepository extends JpaRepository<EntityCategory, UUID> {

    // Dùng findFirst để tránh NonUniqueResultException khi có duplicate code
    Optional<EntityCategory> findFirstByOwnerUserIdAndCodeOrderByCategoryIdAsc(UUID ownerUserId, String code);

    Optional<EntityCategory> findByOwnerUserIdAndNameAndKind(
            UUID ownerUserId,
            String name,
            CategoryKind kind
    );

    List<EntityCategory> findAllByOwnerUserId(UUID ownerUserId);
    List<EntityCategory> findByOwnerUserIdAndActiveTrue(UUID ownerUserId);

    List<EntityCategory> findByOwnerGuestIdAndActiveTrue(UUID ownerGuestId);

    List<EntityCategory> findByOwnerUserId(UUID ownerUserId);

    List<EntityCategory> findByOwnerGuestId(UUID ownerGuestId);

    Optional<EntityCategory> findByCategoryIdAndOwnerUserId(UUID categoryId, UUID ownerUserId);

    Optional<EntityCategory> findByCategoryIdAndOwnerGuestId(UUID categoryId, UUID ownerGuestId);
    void deleteByOwnerUserId(UUID ownerUserId);
    void deleteByOwnerGuestId(UUID ownerGuestId);

    // Find inactive categories (soft deleted)
    List<EntityCategory> findByOwnerUserIdAndActiveFalse(UUID ownerUserId);
}
