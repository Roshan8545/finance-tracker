package com.fintrack.dto.response;

import com.fintrack.entity.enums.CategoryType;

import java.time.Instant;
import java.util.UUID;

public class CategoryResponse {

    private UUID id;
    private String name;
    private CategoryType type;
    private String icon;
    private String colorHex;
    private boolean isSystemDefault;
    private Instant createdAt;

    public CategoryResponse() {
    }

    public CategoryResponse(UUID id, String name, CategoryType type, String icon, String colorHex, boolean isSystemDefault, Instant createdAt) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.icon = icon;
        this.colorHex = colorHex;
        this.isSystemDefault = isSystemDefault;
        this.createdAt = createdAt;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public CategoryType getType() { return type; }
    public void setType(CategoryType type) { this.type = type; }

    public String getIcon() { return icon; }
    public void setIcon(String icon) { this.icon = icon; }

    public String getColorHex() { return colorHex; }
    public void setColorHex(String colorHex) { this.colorHex = colorHex; }

    public boolean isSystemDefault() { return isSystemDefault; }
    public void setSystemDefault(boolean systemDefault) { isSystemDefault = systemDefault; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private UUID id;
        private String name;
        private CategoryType type;
        private String icon;
        private String colorHex;
        private boolean isSystemDefault;
        private Instant createdAt;

        public Builder id(UUID id) { this.id = id; return this; }
        public Builder name(String name) { this.name = name; return this; }
        public Builder type(CategoryType type) { this.type = type; return this; }
        public Builder icon(String icon) { this.icon = icon; return this; }
        public Builder colorHex(String colorHex) { this.colorHex = colorHex; return this; }
        public Builder isSystemDefault(boolean isSystemDefault) { this.isSystemDefault = isSystemDefault; return this; }
        public Builder createdAt(Instant createdAt) { this.createdAt = createdAt; return this; }

        public CategoryResponse build() {
            return new CategoryResponse(id, name, type, icon, colorHex, isSystemDefault, createdAt);
        }
    }
}
