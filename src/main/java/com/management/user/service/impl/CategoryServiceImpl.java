package com.management.user.service.impl;

import com.management.user.dto.CategoryCreateRequest;
import com.management.user.dto.CategoryDto;
import com.management.user.model.EntityCategory;
import com.management.user.repository.EntityCategoryRepository;
import com.management.user.repository.TransactionRepository;
import com.management.user.service.CategoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class CategoryServiceImpl implements CategoryService {

    private final EntityCategoryRepository categoryRepository;
    private final TransactionRepository transactionRepository;

    @Override
    @Transactional(readOnly = true)
    public List<CategoryDto> getCategoriesForOwner(UUID userId, UUID guestId, boolean activeOnly) {
        List<EntityCategory> entities;

        if (userId != null) {
            entities = activeOnly
                    ? categoryRepository.findByOwnerUserIdAndActiveTrue(userId)
                    : categoryRepository.findByOwnerUserId(userId);
        } else if (guestId != null) {
            entities = activeOnly
                    ? categoryRepository.findByOwnerGuestIdAndActiveTrue(guestId)
                    : categoryRepository.findByOwnerGuestId(guestId);
        } else {
            throw new IllegalStateException("Missing owner (userId or guestId)");
        }

        return entities.stream().map(this::toDto).toList();
    }

    @Override
    @Transactional
    public CategoryDto createCategoryForOwner(UUID userId, UUID guestId, CategoryCreateRequest request) {
        if (userId == null && guestId == null) {
            throw new IllegalStateException("Missing owner (userId or guestId)");
        }

        // XOR constraint: chỉ set 1 owner (userId HOẶC guestId), không set cả 2
        EntityCategory.EntityCategoryBuilder builder = EntityCategory.builder()
                .code(request.getCode())
                .name(request.getName())
                .kind(request.getKind())
                .parentId(request.getParentId())
                .icon(request.getIcon())
                .color(request.getColor())
                .description(request.getDescription())
                .jarId(request.getJarId())
                .jarCode(request.getJarCode())
                .parentCode(request.getParentCode())
                .active(true);

        if (userId != null) {
            builder.ownerUserId(userId);
        } else {
            builder.ownerGuestId(guestId);
        }

        EntityCategory entity = builder.build();

        entity = categoryRepository.save(entity);
        return toDto(entity);
    }
    @Override
    @Transactional
    public CategoryDto updateCategoryForOwner(UUID categoryId, UUID userId, UUID guestId, CategoryCreateRequest request) {
        if (userId == null && guestId == null) {
            throw new IllegalStateException("Missing owner (userId or guestId)");
        }

        EntityCategory entity;
        if (userId != null) {
            entity = categoryRepository.findByCategoryIdAndOwnerUserId(categoryId, userId)
                    .orElseThrow(() -> new IllegalArgumentException("Category not found for user"));
        } else {
            entity = categoryRepository.findByCategoryIdAndOwnerGuestId(categoryId, guestId)
                    .orElseThrow(() -> new IllegalArgumentException("Category not found for guest"));
        }

        if (request.getCode() != null) {
            entity.setCode(request.getCode());
        }
        if (request.getName() != null) {
            entity.setName(request.getName());
        }
        if (request.getKind() != null) {
            entity.setKind(request.getKind());
        }
        if (request.getParentId() != null) {
            entity.setParentId(request.getParentId());
        }
        if (request.getIcon() != null) {
            entity.setIcon(request.getIcon());
        }
        if (request.getColor() != null) {
            entity.setColor(request.getColor());
        }
        if (request.getDescription() != null) {
            entity.setDescription(request.getDescription());
        }
        if (request.getJarId() != null) {
            entity.setJarId(request.getJarId());
        }
        if (request.getJarCode() != null) {
            entity.setJarCode(request.getJarCode());
        }
        if (request.getParentCode() != null) {
            entity.setParentCode(request.getParentCode());
        }

        entity = categoryRepository.save(entity);
        return toDto(entity);
    }

    @Override
    @Transactional
    public void softDeleteCategory(UUID categoryId, UUID userId, UUID guestId) {
        if (userId == null && guestId == null) {
            throw new IllegalStateException("Missing owner (userId or guestId)");
        }

        EntityCategory entity;
        if (userId != null) {
            entity = categoryRepository.findByCategoryIdAndOwnerUserId(categoryId, userId)
                    .orElseThrow(() -> new IllegalArgumentException("Category not found for user"));
        } else {
            entity = categoryRepository.findByCategoryIdAndOwnerGuestId(categoryId, guestId)
                    .orElseThrow(() -> new IllegalArgumentException("Category not found for guest"));
        }

        // Check if category is used by any transaction
        long usageCount = transactionRepository.countByCategoryId(categoryId);
        if (usageCount > 0) {
            // Soft delete: chỉ set active = false
            log.warn("⚠ Category {} is used by {} transactions, performing soft delete", categoryId, usageCount);
            entity.setActive(false);
            categoryRepository.save(entity);
        } else {
            // Hard delete: không có transaction nào dùng
            log.info("✅ Category {} is not used, performing hard delete", categoryId);
            categoryRepository.delete(entity);
        }
    }
    @Override
    @Transactional
    public void deleteAllForOwner(UUID userId, UUID guestId) {
        if (userId == null && guestId == null) {
            throw new IllegalStateException("Missing owner (userId or guestId)");
        }

        List<EntityCategory> categories;
        if (userId != null) {
            categories = categoryRepository.findByOwnerUserId(userId);
        } else {
            categories = categoryRepository.findByOwnerGuestId(guestId);
        }

        for (EntityCategory entity : categories) {
            long usageCount = transactionRepository.countByCategoryId(entity.getCategoryId());
            if (usageCount > 0) {
                // Soft delete
                entity.setActive(false);
                categoryRepository.save(entity);
            } else {
                // Hard delete
                categoryRepository.delete(entity);
            }
        }
    }
    private CategoryDto toDto(EntityCategory e) {
        return CategoryDto.builder()
                .categoryId(e.getCategoryId())
                .code(e.getCode())
                .name(e.getName())
                .kind(e.getKind())
                .parentId(e.getParentId())
                .icon(e.getIcon())
                .color(e.getColor())
                .description(e.getDescription())
                .jarId(e.getJarId())
                .jarCode(e.getJarCode())
                .parentCode(e.getParentCode())
                .active(e.isActive())
                .build();
    }
}
