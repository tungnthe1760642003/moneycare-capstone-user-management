// CategoryTemplateRepository.java
package com.management.user.repository;

import com.management.user.model.CategoryTemplate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface CategoryTemplateRepository extends JpaRepository<CategoryTemplate, UUID> {
    List<CategoryTemplate> findByLocaleAndIsActiveTrueAndVersion(
           String locale, Integer version);
}
