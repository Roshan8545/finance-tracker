package com.fintrack.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public class SavingsGoalRequest {

    @NotBlank(message = "Goal name is required")
    @Size(min = 1, max = 100, message = "Goal name must be between 1 and 100 characters")
    private String name;

    @NotNull(message = "Target amount is required")
    @DecimalMin(value = "1.00", message = "Target amount must be at least 1.00")
    private BigDecimal targetAmount;

    @NotNull(message = "Target date is required")
    @Future(message = "Target date must be in the future")
    private LocalDate targetDate;

    public SavingsGoalRequest() {
    }

    public SavingsGoalRequest(String name, BigDecimal targetAmount, LocalDate targetDate) {
        this.name = name;
        this.targetAmount = targetAmount;
        this.targetDate = targetDate;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public BigDecimal getTargetAmount() { return targetAmount; }
    public void setTargetAmount(BigDecimal targetAmount) { this.targetAmount = targetAmount; }

    public LocalDate getTargetDate() { return targetDate; }
    public void setTargetDate(LocalDate targetDate) { this.targetDate = targetDate; }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String name;
        private BigDecimal targetAmount;
        private LocalDate targetDate;

        public Builder name(String name) { this.name = name; return this; }
        public Builder targetAmount(BigDecimal targetAmount) { this.targetAmount = targetAmount; return this; }
        public Builder targetDate(LocalDate targetDate) { this.targetDate = targetDate; return this; }

        public SavingsGoalRequest build() {
            return new SavingsGoalRequest(name, targetAmount, targetDate);
        }
    }
}
