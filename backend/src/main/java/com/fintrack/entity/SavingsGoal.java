package com.fintrack.entity;

import com.fintrack.entity.enums.GoalStatus;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Savings Goal Entity (Pure Java)
 */
@Entity
@Table(name = "savings_goals", indexes = {
        @Index(name = "idx_goals_user_status", columnList = "user_id, status")
})
public class SavingsGoal extends BaseAuditableEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "target_amount", nullable = false, precision = 19, scale = 4)
    private BigDecimal targetAmount;

    @Column(name = "current_amount", nullable = false, precision = 19, scale = 4)
    private BigDecimal currentAmount = BigDecimal.ZERO;

    @Column(name = "target_date", nullable = false)
    private LocalDate targetDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private GoalStatus status = GoalStatus.IN_PROGRESS;

    @OneToMany(mappedBy = "goal", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<GoalContribution> contributions = new ArrayList<>();

    public SavingsGoal() {
    }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public BigDecimal getTargetAmount() { return targetAmount; }
    public void setTargetAmount(BigDecimal targetAmount) { this.targetAmount = targetAmount; }

    public BigDecimal getCurrentAmount() { return currentAmount; }
    public void setCurrentAmount(BigDecimal currentAmount) { this.currentAmount = currentAmount; }

    public LocalDate getTargetDate() { return targetDate; }
    public void setTargetDate(LocalDate targetDate) { this.targetDate = targetDate; }

    public GoalStatus getStatus() { return status; }
    public void setStatus(GoalStatus status) { this.status = status; }

    public List<GoalContribution> getContributions() { return contributions; }
    public void setContributions(List<GoalContribution> contributions) { this.contributions = contributions; }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private User user;
        private String name;
        private BigDecimal targetAmount;
        private BigDecimal currentAmount = BigDecimal.ZERO;
        private LocalDate targetDate;
        private GoalStatus status = GoalStatus.IN_PROGRESS;
        private List<GoalContribution> contributions = new ArrayList<>();

        public Builder user(User user) { this.user = user; return this; }
        public Builder name(String name) { this.name = name; return this; }
        public Builder targetAmount(BigDecimal targetAmount) { this.targetAmount = targetAmount; return this; }
        public Builder currentAmount(BigDecimal currentAmount) { this.currentAmount = currentAmount; return this; }
        public Builder targetDate(LocalDate targetDate) { this.targetDate = targetDate; return this; }
        public Builder status(GoalStatus status) { this.status = status; return this; }
        public Builder contributions(List<GoalContribution> contributions) { this.contributions = contributions; return this; }

        public SavingsGoal build() {
            SavingsGoal goal = new SavingsGoal();
            goal.setUser(this.user);
            goal.setName(this.name);
            goal.setTargetAmount(this.targetAmount);
            goal.setCurrentAmount(this.currentAmount != null ? this.currentAmount : BigDecimal.ZERO);
            goal.setTargetDate(this.targetDate);
            goal.setStatus(this.status != null ? this.status : GoalStatus.IN_PROGRESS);
            goal.setContributions(this.contributions != null ? this.contributions : new ArrayList<>());
            return goal;
        }
    }
}
