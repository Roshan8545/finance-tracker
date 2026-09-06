package com.fintrack.entity;

import com.fintrack.entity.enums.CategoryType;
import jakarta.persistence.*;

/**
 * Financial Category Entity (Income / Expense) - Pure Java.
 */
@Entity
@Table(name = "categories", indexes = {
        @Index(name = "idx_categories_user_type", columnList = "user_id, type")
})
public class Category extends BaseAuditableEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(name = "name", nullable = false, length = 50)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 20)
    private CategoryType type;

    @Column(name = "icon", nullable = false, length = 50)
    private String icon = "Tag";

    @Column(name = "color_hex", nullable = false, length = 7)
    private String colorHex = "#64748B";

    @Column(name = "is_system_default", nullable = false)
    private boolean isSystemDefault = false;

    public Category() {
    }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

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

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private User user;
        private String name;
        private CategoryType type;
        private String icon = "Tag";
        private String colorHex = "#64748B";
        private boolean isSystemDefault = false;

        public Builder user(User user) { this.user = user; return this; }
        public Builder name(String name) { this.name = name; return this; }
        public Builder type(CategoryType type) { this.type = type; return this; }
        public Builder icon(String icon) { this.icon = icon; return this; }
        public Builder colorHex(String colorHex) { this.colorHex = colorHex; return this; }
        public Builder isSystemDefault(boolean isSystemDefault) { this.isSystemDefault = isSystemDefault; return this; }

        public Category build() {
            Category category = new Category();
            category.setUser(this.user);
            category.setName(this.name);
            category.setType(this.type);
            category.setIcon(this.icon != null ? this.icon : "Tag");
            category.setColorHex(this.colorHex != null ? this.colorHex : "#64748B");
            category.setSystemDefault(this.isSystemDefault);
            return category;
        }
    }
}
