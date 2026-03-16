package com.management.user.repository;

import com.management.user.model.JarTemplate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface JarTemplateRepository extends JpaRepository<JarTemplate, UUID> {
    List<JarTemplate> findByLocaleAndIsActiveTrueAndVersion(
            String locale, Integer version);
    Optional<JarTemplate> findTopByLocaleAndIsActiveTrueOrderByVersionDesc(
            String locale);
}
