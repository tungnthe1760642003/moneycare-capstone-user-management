package com.management.user.repository;

import com.management.user.model.BotTone;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BotToneRepository extends JpaRepository<BotTone, UUID> {
    Optional<BotTone> findByTonesCodeAndIsActiveTrue(String tonesCode);
    List<BotTone> findAllByIsActiveTrueOrderByTonesCodeAsc();
}