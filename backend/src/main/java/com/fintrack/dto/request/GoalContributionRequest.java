package com.fintrack.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.UUID;

public class GoalContributionRequest {

    @NotNull(message = "Contribution amount is required")
    @DecimalMin(value = "0.01", message = "Contribution amount must be at least 0.01")
    private BigDecimal amount;

    private UUID accountId; // Optional: deduct from this account

    @Size(max = 255, message = "Notes cannot exceed 255 characters")
    private String notes;

    public GoalContributionRequest() {
    }

    public GoalContributionRequest(BigDecimal amount, UUID accountId, String notes) {
        this.amount = amount;
        this.accountId = accountId;
        this.notes = notes;
    }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public UUID getAccountId() { return accountId; }
    public void setAccountId(UUID accountId) { this.accountId = accountId; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private BigDecimal amount;
        private UUID accountId;
        private String notes;

        public Builder amount(BigDecimal amount) { this.amount = amount; return this; }
        public Builder accountId(UUID accountId) { this.accountId = accountId; return this; }
        public Builder notes(String notes) { this.notes = notes; return this; }

        public GoalContributionRequest build() {
            return new GoalContributionRequest(amount, accountId, notes);
        }
    }
}
