package com.fintrack.service;

import com.fintrack.dto.request.CategoryRequest;
import com.fintrack.dto.response.CategoryResponse;
import com.fintrack.entity.enums.CategoryType;

import java.util.List;
import java.util.UUID;

public interface CategoryService {

    List<CategoryResponse> getAllCategoriesForUser(UUID userId);

    List<CategoryResponse> getCategoriesByTypeForUser(UUID userId, CategoryType type);

    CategoryResponse getCategoryById(UUID categoryId, UUID userId);

    CategoryResponse createCustomCategory(UUID userId, CategoryRequest request);

    void deleteCustomCategory(UUID categoryId, UUID userId);
}
