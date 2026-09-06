package com.fintrack.dto.response;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public class GoalContributionResponse {

    private UUID id;
    private UUID goalId;
    private String goalName;
    private UUID transactionId;
    private BigDecimal amount;
    private Instant contributionDate;
    private String notes;
    private Instant createdAt;

    public GoalContributionResponse() {
    }

    public GoalContributionResponse(UUID id, UUID goalId, String goalName, UUID transactionId,
                                  BigDecimal amount, Instant contributionDate, String notes, Instant createdAt) {
        this.id = id;
        this.goalId = goalId;
        this.goalName = goalName;
        this.transactionId = transactionId;
        this.amount = amount;
        this.contributionDate = contributionDate;
        this.notes = notes;
        this.createdAt = createdAt;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public UUID getGoalId() { return goalId; }
    public void setGoalId(UUID goalId) { this.goalId = goalId; }

    public String getGoalName() { return goalName; }
    public void setGoalName(String goalName) { this.goalName = goalName; }

    public UUID getTransactionId() { return transactionId; }
    public void setTransactionId(UUID transactionId) { this.transactionId = transactionId; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public Instant getContributionDate() { return contributionDate; }
    public void setContributionDate(Instant contributionDate) { this.contributionDate = contributionDate; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private UUID id;
        private UUID goalId;
        private String goalName;
        private UUID transactionId;
        private BigDecimal amount;
        private Instant contributionDate;
        private String notes;
        private Instant createdAt;

        public Builder id(UUID id) { this.id = id; return this; }
        public Builder goalId(UUID goalId) { this.goalId = goalId; return this; }
        public Builder goalName(String goalName) { this.goalName = goalName; return this; }
        public Builder transactionId(UUID transactionId) { this.transactionId = transactionId; return this; }
        public Builder amount(BigDecimal amount) { this.amount = amount; return this; }
        public Builder contributionDate(Instant contributionDate) { this.contributionDate = contributionDate; return this; }
        public Builder notes(String notes) { this.notes = notes; return this; }
        public Builder createdAt(Instant createdAt) { this.createdAt = createdAt; return this; }

        public GoalContributionResponse build() {
            return new GoalContributionResponse(id, goalId, goalName, transactionId, amount, contributionDate, notes, createdAt);
        }
    }
}
