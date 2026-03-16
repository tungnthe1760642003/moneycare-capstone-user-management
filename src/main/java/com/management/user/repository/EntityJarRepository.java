package com.management.user.repository;

import com.management.user.model.EntityJar;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface EntityJarRepository extends JpaRepository<EntityJar, UUID> {
    Optional<EntityJar> findByOwnerUserIdAndCode(UUID ownerUserId, String code);
    List<EntityJar> findAllByOwnerUserId(UUID ownerUserId);
}


