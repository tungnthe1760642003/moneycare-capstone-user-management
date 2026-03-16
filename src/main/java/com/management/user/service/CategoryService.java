package com.management.user.service;

import com.management.user.dto.CategoryCreateRequest;
import com.management.user.dto.CategoryDto;

import java.util.List;
import java.util.UUID;

public interface CategoryService {

    List<CategoryDto> getCategoriesForOwner(UUID userId, UUID guestId, boolean activeOnly);

    CategoryDto createCategoryForOwner(UUID userId, UUID guestId, CategoryCreateRequest request);

    void softDeleteCategory(UUID categoryId, UUID userId, UUID guestId);

    CategoryDto updateCategoryForOwner(UUID categoryId, UUID userId, UUID guestId, CategoryCreateRequest body);

    void deleteAllForOwner(UUID userId, UUID guestId);

}
