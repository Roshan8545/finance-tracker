package com.fintrack.dto.request;

import com.fintrack.entity.enums.PaymentMethod;
import com.fintrack.entity.enums.TransactionType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public class TransactionRequest {

    @NotNull(message = "Account ID is required")
    private UUID accountId;

    private UUID categoryId;

    private UUID targetAccountId;

    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.01", message = "Amount must be greater than zero")
    private BigDecimal amount;

    @NotNull(message = "Transaction type is required (INCOME, EXPENSE, or TRANSFER)")
    private TransactionType type;

    @NotBlank(message = "Description is required")
    @Size(min = 1, max = 255, message = "Description must be between 1 and 255 characters")
    private String description;

    private Instant transactionDate = Instant.now();

    private PaymentMethod paymentMethod = PaymentMethod.OTHER;

    private String notes;

    public TransactionRequest() {
    }

    public TransactionRequest(UUID accountId, UUID categoryId, UUID targetAccountId, BigDecimal amount,
                              TransactionType type, String description, Instant transactionDate,
                              PaymentMethod paymentMethod, String notes) {
        this.accountId = accountId;
        this.categoryId = categoryId;
        this.targetAccountId = targetAccountId;
        this.amount = amount;
        this.type = type;
        this.description = description;
        this.transactionDate = transactionDate != null ? transactionDate : Instant.now();
        this.paymentMethod = paymentMethod != null ? paymentMethod : PaymentMethod.OTHER;
        this.notes = notes;
    }

    public UUID getAccountId() { return accountId; }
    public void setAccountId(UUID accountId) { this.accountId = accountId; }

    public UUID getCategoryId() { return categoryId; }
    public void setCategoryId(UUID categoryId) { this.categoryId = categoryId; }

    public UUID getTargetAccountId() { return targetAccountId; }
    public void setTargetAccountId(UUID targetAccountId) { this.targetAccountId = targetAccountId; }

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

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private UUID accountId;
        private UUID categoryId;
        private UUID targetAccountId;
        private BigDecimal amount;
        private TransactionType type;
        private String description;
        private Instant transactionDate = Instant.now();
        private PaymentMethod paymentMethod = PaymentMethod.OTHER;
        private String notes;

        public Builder accountId(UUID accountId) { this.accountId = accountId; return this; }
        public Builder categoryId(UUID categoryId) { this.categoryId = categoryId; return this; }
        public Builder targetAccountId(UUID targetAccountId) { this.targetAccountId = targetAccountId; return this; }
        public Builder amount(BigDecimal amount) { this.amount = amount; return this; }
        public Builder type(TransactionType type) { this.type = type; return this; }
        public Builder description(String description) { this.description = description; return this; }
        public Builder transactionDate(Instant transactionDate) { this.transactionDate = transactionDate; return this; }
        public Builder paymentMethod(PaymentMethod paymentMethod) { this.paymentMethod = paymentMethod; return this; }
        public Builder notes(String notes) { this.notes = notes; return this; }

        public TransactionRequest build() {
            return new TransactionRequest(accountId, categoryId, targetAccountId, amount, type, description, transactionDate, paymentMethod, notes);
        }
    }
}
