package com.management.user.controller;

import com.management.user.Utils.CookieUtil;
import com.management.user.dto.CategoryCreateRequest;
import com.management.user.dto.CategoryDto;
import com.management.user.service.CategoryService;
import com.management.user.service.SeedDefaultsService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;
    private final SeedDefaultsService seedService;

    @GetMapping
    public ResponseEntity<List<CategoryDto>> getMyCategories(
            @RequestParam(name = "activeOnly", defaultValue = "true") boolean activeOnly,
            HttpServletRequest request
    ) {
        String userIdStr = (String) request.getAttribute("userId");
        UUID userId = userIdStr != null ? UUID.fromString(userIdStr) : null;

        // guestId từ cookie GUEST_ID
        String guestIdCookie = CookieUtil.getCookie("GUEST_ID", request);
        UUID guestId = (guestIdCookie != null && !guestIdCookie.isBlank())
                ? UUID.fromString(guestIdCookie)
                : null;

        List<CategoryDto> result = categoryService.getCategoriesForOwner(userId, guestId, activeOnly);
        return ResponseEntity.ok(result);
    }

    @PostMapping
    public ResponseEntity<CategoryDto> createCategory(
            @Valid @RequestBody CategoryCreateRequest body,
            HttpServletRequest request
    ) {
        String userIdStr = (String) request.getAttribute("userId");
        UUID userId = userIdStr != null ? UUID.fromString(userIdStr) : null;

        String guestIdCookie = CookieUtil.getCookie("GUEST_ID", request);
        UUID guestId = (guestIdCookie != null && !guestIdCookie.isBlank())
                ? UUID.fromString(guestIdCookie)
                : null;

        CategoryDto dto = categoryService.createCategoryForOwner(userId, guestId, body);
        return ResponseEntity.ok(dto);
    }
    @PutMapping("/{id}")
    public ResponseEntity<CategoryDto> updateCategory(
            @PathVariable("id") UUID id,
            @Valid @RequestBody CategoryCreateRequest body,
            HttpServletRequest request
    ) {
        String userIdStr = (String) request.getAttribute("userId");
        UUID userId = userIdStr != null ? UUID.fromString(userIdStr) : null;

        String guestIdCookie = CookieUtil.getCookie("GUEST_ID", request);
        UUID guestId = (guestIdCookie != null && !guestIdCookie.isBlank())
                ? UUID.fromString(guestIdCookie)
                : null;

        CategoryDto dto = categoryService.updateCategoryForOwner(id, userId, guestId, body);
        return ResponseEntity.ok(dto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCategory(
            @PathVariable("id") UUID id,
            HttpServletRequest request
    ) {
        String userIdStr = (String) request.getAttribute("userId");
        UUID userId = userIdStr != null ? UUID.fromString(userIdStr) : null;

        String guestIdCookie = CookieUtil.getCookie("GUEST_ID", request);
        UUID guestId = (guestIdCookie != null && !guestIdCookie.isBlank())
                ? UUID.fromString(guestIdCookie)
                : null;

        categoryService.softDeleteCategory(id, userId, guestId);
        return ResponseEntity.noContent().build();
    }
    @PostMapping("/reset")
    public ResponseEntity<List<CategoryDto>> resetMyCategories(HttpServletRequest request) {
        String userIdStr = (String) request.getAttribute("userId");
        UUID userId = userIdStr != null ? UUID.fromString(userIdStr) : null;

        if (userId == null) {
            return ResponseEntity.badRequest().build();
        }

        categoryService.deleteAllForOwner(userId,null);
        seedService.resetAndSeedForUser(userId, null, null);

        List<CategoryDto> result = categoryService.getCategoriesForOwner(userId, null, true);
        return ResponseEntity.ok(result);
    }

}
