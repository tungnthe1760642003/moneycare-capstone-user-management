package com.management.user.dto;

import com.management.user.model.CategoryKind;
import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CategoryDto {
    private UUID categoryId;
    private String code;
    private String name;
    private CategoryKind kind;
    private UUID parentId;
    private String icon;
    private String color;
    private String description;
    private UUID jarId;
    private String jarCode;
    private String parentCode;
    private boolean active;
}
