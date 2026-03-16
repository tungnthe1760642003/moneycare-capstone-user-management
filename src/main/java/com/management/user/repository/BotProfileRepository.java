// com.management.user.repository.BotProfileRepository.java
package com.management.user.repository;

import com.management.user.model.BotProfile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface BotProfileRepository extends JpaRepository<BotProfile, UUID> {
    Optional<BotProfile> findFirstByOwnerUserIdOrderByCreatedAtAsc(UUID ownerUserId);
    Optional<BotProfile> findByOwnerUserId(UUID ownerUserId);

}
