package com.fintrack.controller;

import com.fintrack.dto.request.CategoryRequest;
import com.fintrack.dto.response.ApiResponse;
import com.fintrack.dto.response.CategoryResponse;
import com.fintrack.entity.enums.CategoryType;
import com.fintrack.security.UserDetailsImpl;
import com.fintrack.service.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/categories")
@Tag(name = "Categories", description = "Income & Expense Categories Management")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping
    @Operation(summary = "Get all categories available to current user (system defaults + custom)")
    public ResponseEntity<ApiResponse<List<CategoryResponse>>> getAllCategories(
            @AuthenticationPrincipal UserDetailsImpl currentUser,
            @RequestParam(required = false) CategoryType type) {

        List<CategoryResponse> categories = type != null
                ? categoryService.getCategoriesByTypeForUser(currentUser.getId(), type)
                : categoryService.getAllCategoriesForUser(currentUser.getId());

        return ResponseEntity.ok(ApiResponse.success(categories));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get category by ID")
    public ResponseEntity<ApiResponse<CategoryResponse>> getCategoryById(
            @AuthenticationPrincipal UserDetailsImpl currentUser,
            @PathVariable UUID id) {

        CategoryResponse category = categoryService.getCategoryById(id, currentUser.getId());
        return ResponseEntity.ok(ApiResponse.success(category));
    }

    @PostMapping
    @Operation(summary = "Create custom category")
    public ResponseEntity<ApiResponse<CategoryResponse>> createCustomCategory(
            @AuthenticationPrincipal UserDetailsImpl currentUser,
            @Valid @RequestBody CategoryRequest request) {

        CategoryResponse response = categoryService.createCustomCategory(currentUser.getId(), request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Category created successfully", response));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete custom category (System defaults cannot be deleted)")
    public ResponseEntity<ApiResponse<Void>> deleteCategory(
            @AuthenticationPrincipal UserDetailsImpl currentUser,
            @PathVariable UUID id) {

        categoryService.deleteCustomCategory(id, currentUser.getId());
        return ResponseEntity.ok(ApiResponse.success("Category deleted successfully", null));
    }
}
