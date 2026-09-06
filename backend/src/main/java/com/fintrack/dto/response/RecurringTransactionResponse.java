package com.fintrack.dto.response;

import com.fintrack.entity.enums.Frequency;
import com.fintrack.entity.enums.TransactionType;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public class RecurringTransactionResponse {

    private UUID id;
    private UUID accountId;
    private String accountName;
    private UUID categoryId;
    private String categoryName;
    private BigDecimal amount;
    private TransactionType type;
    private String description;
    private Frequency frequency;
    private LocalDate startDate;
    private LocalDate nextRunDate;
    private LocalDate endDate;
    private boolean isActive;
    private Instant lastProcessedAt;
    private Instant createdAt;
    private Instant updatedAt;

    public RecurringTransactionResponse() {
    }

    public RecurringTransactionResponse(UUID id, UUID accountId, String accountName, UUID categoryId,
                                        String categoryName, BigDecimal amount, TransactionType type,
                                        String description, Frequency frequency, LocalDate startDate,
                                        LocalDate nextRunDate, LocalDate endDate, boolean isActive,
                                        Instant lastProcessedAt, Instant createdAt, Instant updatedAt) {
        this.id = id;
        this.accountId = accountId;
        this.accountName = accountName;
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.amount = amount;
        this.type = type;
        this.description = description;
        this.frequency = frequency;
        this.startDate = startDate;
        this.nextRunDate = nextRunDate;
        this.endDate = endDate;
        this.isActive = isActive;
        this.lastProcessedAt = lastProcessedAt;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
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

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public TransactionType getType() { return type; }
    public void setType(TransactionType type) { this.type = type; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Frequency getFrequency() { return frequency; }
    public void setFrequency(Frequency frequency) { this.frequency = frequency; }

    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }

    public LocalDate getNextRunDate() { return nextRunDate; }
    public void setNextRunDate(LocalDate nextRunDate) { this.nextRunDate = nextRunDate; }

    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }

    public Instant getLastProcessedAt() { return lastProcessedAt; }
    public void setLastProcessedAt(Instant lastProcessedAt) { this.lastProcessedAt = lastProcessedAt; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private UUID id;
        private UUID accountId;
        private String accountName;
        private UUID categoryId;
        private String categoryName;
        private BigDecimal amount;
        private TransactionType type;
        private String description;
        private Frequency frequency;
        private LocalDate startDate;
        private LocalDate nextRunDate;
        private LocalDate endDate;
        private boolean isActive;
        private Instant lastProcessedAt;
        private Instant createdAt;
        private Instant updatedAt;

        public Builder id(UUID id) { this.id = id; return this; }
        public Builder accountId(UUID accountId) { this.accountId = accountId; return this; }
        public Builder accountName(String accountName) { this.accountName = accountName; return this; }
        public Builder categoryId(UUID categoryId) { this.categoryId = categoryId; return this; }
        public Builder categoryName(String categoryName) { this.categoryName = categoryName; return this; }
        public Builder amount(BigDecimal amount) { this.amount = amount; return this; }
        public Builder type(TransactionType type) { this.type = type; return this; }
        public Builder description(String description) { this.description = description; return this; }
        public Builder frequency(Frequency frequency) { this.frequency = frequency; return this; }
        public Builder startDate(LocalDate startDate) { this.startDate = startDate; return this; }
        public Builder nextRunDate(LocalDate nextRunDate) { this.nextRunDate = nextRunDate; return this; }
        public Builder endDate(LocalDate endDate) { this.endDate = endDate; return this; }
        public Builder isActive(boolean isActive) { this.isActive = isActive; return this; }
        public Builder lastProcessedAt(Instant lastProcessedAt) { this.lastProcessedAt = lastProcessedAt; return this; }
        public Builder createdAt(Instant createdAt) { this.createdAt = createdAt; return this; }
        public Builder updatedAt(Instant updatedAt) { this.updatedAt = updatedAt; return this; }

        public RecurringTransactionResponse build() {
            return new RecurringTransactionResponse(id, accountId, accountName, categoryId, categoryName,
                    amount, type, description, frequency, startDate, nextRunDate, endDate, isActive,
                    lastProcessedAt, createdAt, updatedAt);
        }
    }
}
