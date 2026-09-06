package com.fintrack.dto.request;

import com.fintrack.entity.enums.CategoryType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class CategoryRequest {

    @NotBlank(message = "Category name is required")
    @Size(min = 1, max = 50, message = "Category name must be between 1 and 50 characters")
    private String name;

    @NotNull(message = "Category type is required (INCOME or EXPENSE)")
    private CategoryType type;

    private String icon = "Tag";

    @Pattern(regexp = "^#[0-9A-Fa-f]{6}$", message = "Color must be a valid 6-character hex code (e.g. #3B82F6)")
    private String colorHex = "#64748B";

    public CategoryRequest() {
    }

    public CategoryRequest(String name, CategoryType type, String icon, String colorHex) {
        this.name = name;
        this.type = type;
        this.icon = icon != null ? icon : "Tag";
        this.colorHex = colorHex != null ? colorHex : "#64748B";
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public CategoryType getType() { return type; }
    public void setType(CategoryType type) { this.type = type; }

    public String getIcon() { return icon; }
    public void setIcon(String icon) { this.icon = icon; }

    public String getColorHex() { return colorHex; }
    public void setColorHex(String colorHex) { this.colorHex = colorHex; }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String name;
        private CategoryType type;
        private String icon = "Tag";
        private String colorHex = "#64748B";

        public Builder name(String name) { this.name = name; return this; }
        public Builder type(CategoryType type) { this.type = type; return this; }
        public Builder icon(String icon) { this.icon = icon; return this; }
        public Builder colorHex(String colorHex) { this.colorHex = colorHex; return this; }

        public CategoryRequest build() {
            return new CategoryRequest(name, type, icon, colorHex);
        }
    }
}
