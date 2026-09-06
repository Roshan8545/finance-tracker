package com.fintrack.dto.response;

import com.fintrack.entity.enums.PaymentMethod;
import com.fintrack.entity.enums.TransactionType;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public class TransactionResponse {

    private UUID id;
    private UUID accountId;
    private String accountName;
    private UUID categoryId;
    private String categoryName;
    private UUID targetAccountId;
    private String targetAccountName;
    private BigDecimal amount;
    private TransactionType type;
    private String description;
    private Instant transactionDate;
    private PaymentMethod paymentMethod;
    private String notes;
    private Instant createdAt;

    public TransactionResponse() {
    }

    public TransactionResponse(UUID id, UUID accountId, String accountName, UUID categoryId, String categoryName,
                               UUID targetAccountId, String targetAccountName, BigDecimal amount,
                               TransactionType type, String description, Instant transactionDate,
                               PaymentMethod paymentMethod, String notes, Instant createdAt) {
        this.id = id;
        this.accountId = accountId;
        this.accountName = accountName;
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.targetAccountId = targetAccountId;
        this.targetAccountName = targetAccountName;
        this.amount = amount;
        this.type = type;
        this.description = description;
        this.transactionDate = transactionDate;
        this.paymentMethod = paymentMethod;
        this.notes = notes;
        this.createdAt = createdAt;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public UUID getAccountId() { return accountId; }
    public void setAccountId(UUID accountId) { this.accountId = accountId; }

    public String getAccountName() { return accountName; }
    public void setAccountName(String accountName) { this.accountName = accountName; }

    public UUID getCategoryId() { return categoryId; }
    public void setCategoryId(UUID categoryId) { this.categoryId = categoryId; }

    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }

    public UUID getTargetAccountId() { return targetAccountId; }
    public void setTargetAccountId(UUID targetAccountId) { this.targetAccountId = targetAccountId; }

    public String getTargetAccountName() { return targetAccountName; }
    public void setTargetAccountName(String targetAccountName) { this.targetAccountName = targetAccountName; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public TransactionType getType() { return type; }
    public void setType(TransactionType type) { this.type = type; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Instant getTransactionDate() { return transactionDate; }
    public void setTransactionDate(Instant transactionDate) { this.transactionDate = transactionDate; }

    public PaymentMethod getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(PaymentMethod paymentMethod) { this.paymentMethod = paymentMethod; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private UUID id;
        private UUID accountId;
        private String accountName;
        private UUID categoryId;
        private String categoryName;
        private UUID targetAccountId;
        private String targetAccountName;
        private BigDecimal amount;
        private TransactionType type;
        private String description;
        private Instant transactionDate;
        private PaymentMethod paymentMethod;
        private String notes;
        private Instant createdAt;

        public Builder id(UUID id) { this.id = id; return this; }
        public Builder accountId(UUID accountId) { this.accountId = accountId; return this; }
        public Builder accountName(String accountName) { this.accountName = accountName; return this; }
        public Builder categoryId(UUID categoryId) { this.categoryId = categoryId; return this; }
        public Builder categoryName(String categoryName) { this.categoryName = categoryName; return this; }
        public Builder targetAccountId(UUID targetAccountId) { this.targetAccountId = targetAccountId; return this; }
        public Builder targetAccountName(String targetAccountName) { this.targetAccountName = targetAccountName; return this; }
        public Builder amount(BigDecimal amount) { this.amount = amount; return this; }
        public Builder type(TransactionType type) { this.type = type; return this; }
        public Builder description(String description) { this.description = description; return this; }
        public Builder transactionDate(Instant transactionDate) { this.transactionDate = transactionDate; return this; }
        public Builder paymentMethod(PaymentMethod paymentMethod) { this.paymentMethod = paymentMethod; return this; }
        public Builder notes(String notes) { this.notes = notes; return this; }
        public Builder createdAt(Instant createdAt) { this.createdAt = createdAt; return this; }

        public TransactionResponse build() {
            return new TransactionResponse(id, accountId, accountName, categoryId, categoryName,
                    targetAccountId, targetAccountName, amount, type, description, transactionDate, paymentMethod, notes, createdAt);
        }
    }
}
