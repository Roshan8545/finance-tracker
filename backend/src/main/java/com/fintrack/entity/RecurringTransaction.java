package com.fintrack.entity;

import com.fintrack.entity.enums.Frequency;
import com.fintrack.entity.enums.TransactionType;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

/**
 * Recurring Transaction Schedule Entity (Pure Java)
 */
@Entity
@Table(name = "recurring_transactions", indexes = {
        @Index(name = "idx_recurring_next_run", columnList = "next_run_date, is_active"),
        @Index(name = "idx_recurring_user", columnList = "user_id")
})
public class RecurringTransaction extends BaseAuditableEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "account_id", nullable = false)
    private Account account;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private Category category;

    @Column(name = "amount", nullable = false, precision = 19, scale = 4)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 20)
    private TransactionType type;

    @Column(name = "description", nullable = false)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "frequency", nullable = false, length = 20)
    private Frequency frequency;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "next_run_date", nullable = false)
    private LocalDate nextRunDate;

    @Column(name = "end_date")
    private LocalDate endDate;

    @Column(name = "is_active", nullable = false)
    private boolean isActive = true;

    @Column(name = "last_processed_at")
    private Instant lastProcessedAt;

    public RecurringTransaction() {
    }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public Account getAccount() { return account; }
    public void setAccount(Account account) { this.account = account; }

    public Category getCategory() { return category; }
    public void setCategory(Category category) { this.category = category; }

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

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private User user;
        private Account account;
        private Category category;
        private BigDecimal amount;
        private TransactionType type;
        private String description;
        private Frequency frequency;
        private LocalDate startDate;
        private LocalDate nextRunDate;
        private LocalDate endDate;
        private boolean isActive = true;
        private Instant lastProcessedAt;

        public Builder user(User user) { this.user = user; return this; }
        public Builder account(Account account) { this.account = account; return this; }
        public Builder category(Category category) { this.category = category; return this; }
        public Builder amount(BigDecimal amount) { this.amount = amount; return this; }
        public Builder type(TransactionType type) { this.type = type; return this; }
        public Builder description(String description) { this.description = description; return this; }
        public Builder frequency(Frequency frequency) { this.frequency = frequency; return this; }
        public Builder startDate(LocalDate startDate) { this.startDate = startDate; return this; }
        public Builder nextRunDate(LocalDate nextRunDate) { this.nextRunDate = nextRunDate; return this; }
        public Builder endDate(LocalDate endDate) { this.endDate = endDate; return this; }
        public Builder isActive(boolean isActive) { this.isActive = isActive; return this; }
        public Builder lastProcessedAt(Instant lastProcessedAt) { this.lastProcessedAt = lastProcessedAt; return this; }

        public RecurringTransaction build() {
            RecurringTransaction rt = new RecurringTransaction();
            rt.setUser(this.user);
            rt.setAccount(this.account);
            rt.setCategory(this.category);
            rt.setAmount(this.amount);
            rt.setType(this.type);
            rt.setDescription(this.description);
            rt.setFrequency(this.frequency);
            rt.setStartDate(this.startDate);
            rt.setNextRunDate(this.nextRunDate);
            rt.setEndDate(this.endDate);
            rt.setActive(this.isActive);
            rt.setLastProcessedAt(this.lastProcessedAt);
            return rt;
        }
    }
}
