package com.management.user.dto;

import lombok.*;
import com.management.user.model.CategoryKind;
import java.util.UUID;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CategoryCreateRequest {

    private String code;

    @NotBlank(message = "Category name is required")
    private String name;

    @NotNull(message = "Category kind is required")
    private CategoryKind kind;

    @NotBlank(message = "Description is required")
    private String description;

    // OPTIONAL fields giữ nguyên
    private UUID parentId;
    private String icon;
    private String color;
    private UUID jarId;
    private String jarCode;
    private String parentCode;
}
