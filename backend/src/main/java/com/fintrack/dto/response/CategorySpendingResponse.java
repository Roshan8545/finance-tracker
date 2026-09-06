package com.fintrack.dto.response;

import java.math.BigDecimal;
import java.util.UUID;

public class CategorySpendingResponse {

    private UUID categoryId;
    private String categoryName;
    private String colorHex;
    private String icon;
    private BigDecimal amount;
    private BigDecimal percentageOfTotal;

    public CategorySpendingResponse() {
    }

    public CategorySpendingResponse(UUID categoryId, String categoryName, String colorHex,
                                    String icon, BigDecimal amount, BigDecimal percentageOfTotal) {
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.colorHex = colorHex;
        this.icon = icon;
        this.amount = amount;
        this.percentageOfTotal = percentageOfTotal;
    }

    public UUID getCategoryId() { return categoryId; }
    public void setCategoryId(UUID categoryId) { this.categoryId = categoryId; }

    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }

    public String getColorHex() { return colorHex; }
    public void setColorHex(String colorHex) { this.colorHex = colorHex; }

    public String getIcon() { return icon; }
    public void setIcon(String icon) { this.icon = icon; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public BigDecimal getPercentageOfTotal() { return percentageOfTotal; }
    public void setPercentageOfTotal(BigDecimal percentageOfTotal) { this.percentageOfTotal = percentageOfTotal; }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private UUID categoryId;
        private String categoryName;
        private String colorHex;
        private String icon;
        private BigDecimal amount;
        private BigDecimal percentageOfTotal;

        public Builder categoryId(UUID categoryId) { this.categoryId = categoryId; return this; }
        public Builder categoryName(String categoryName) { this.categoryName = categoryName; return this; }
        public Builder colorHex(String colorHex) { this.colorHex = colorHex; return this; }
        public Builder icon(String icon) { this.icon = icon; return this; }
        public Builder amount(BigDecimal amount) { this.amount = amount; return this; }
        public Builder percentageOfTotal(BigDecimal percentageOfTotal) { this.percentageOfTotal = percentageOfTotal; return this; }

        public CategorySpendingResponse build() {
            return new CategorySpendingResponse(categoryId, categoryName, colorHex, icon, amount, percentageOfTotal);
        }
    }
}
