package com.fintrack.mapper;

import com.fintrack.dto.response.CategoryResponse;
import com.fintrack.entity.Category;
import org.springframework.stereotype.Component;

@Component
public class CategoryMapper {

    public CategoryResponse toResponse(Category category) {
        if (category == null) {
            return null;
        }

        return CategoryResponse.builder()
                .id(category.getId())
                .name(category.getName())
                .type(category.getType())
                .icon(category.getIcon())
                .colorHex(category.getColorHex())
                .isSystemDefault(category.isSystemDefault())
                .createdAt(category.getCreatedAt())
                .build();
    }
}
