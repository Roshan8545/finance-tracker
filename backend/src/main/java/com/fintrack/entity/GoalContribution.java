package com.fintrack.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Goal Contribution History Entity (Pure Java)
 */
@Entity
@Table(name = "goal_contributions", indexes = {
        @Index(name = "idx_contributions_goal", columnList = "goal_id"),
        @Index(name = "idx_contributions_user", columnList = "user_id")
})
public class GoalContribution {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "goal_id", nullable = false)
    private SavingsGoal goal;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "transaction_id")
    private Transaction transaction;

    @Column(name = "amount", nullable = false, precision = 19, scale = 4)
    private BigDecimal amount;

    @Column(name = "contribution_date", nullable = false)
    private Instant contributionDate = Instant.now();

    @Column(name = "notes")
    private String notes;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    public GoalContribution() {
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public SavingsGoal getGoal() { return goal; }
    public void setGoal(SavingsGoal goal) { this.goal = goal; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public Transaction getTransaction() { return transaction; }
    public void setTransaction(Transaction transaction) { this.transaction = transaction; }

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
        private SavingsGoal goal;
        private User user;
        private Transaction transaction;
        private BigDecimal amount;
        private Instant contributionDate = Instant.now();
        private String notes;

        public Builder id(UUID id) { this.id = id; return this; }
        public Builder goal(SavingsGoal goal) { this.goal = goal; return this; }
        public Builder user(User user) { this.user = user; return this; }
        public Builder transaction(Transaction transaction) { this.transaction = transaction; return this; }
        public Builder amount(BigDecimal amount) { this.amount = amount; return this; }
        public Builder contributionDate(Instant contributionDate) { this.contributionDate = contributionDate; return this; }
        public Builder notes(String notes) { this.notes = notes; return this; }

        public GoalContribution build() {
            GoalContribution gc = new GoalContribution();
            gc.setId(this.id);
            gc.setGoal(this.goal);
            gc.setUser(this.user);
            gc.setTransaction(this.transaction);
            gc.setAmount(this.amount);
            gc.setContributionDate(this.contributionDate != null ? this.contributionDate : Instant.now());
            gc.setNotes(this.notes);
            return gc;
        }
    }
}
