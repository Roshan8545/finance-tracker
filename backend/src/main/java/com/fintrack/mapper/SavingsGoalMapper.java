package com.fintrack.mapper;

import com.fintrack.dto.response.GoalContributionResponse;
import com.fintrack.dto.response.SavingsGoalResponse;
import com.fintrack.entity.GoalContribution;
import com.fintrack.entity.SavingsGoal;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Component
public class SavingsGoalMapper {

    public SavingsGoalResponse toResponse(SavingsGoal goal) {
        if (goal == null) {
            return null;
        }

        BigDecimal target = goal.getTargetAmount() != null ? goal.getTargetAmount() : BigDecimal.ZERO;
        BigDecimal current = goal.getCurrentAmount() != null ? goal.getCurrentAmount() : BigDecimal.ZERO;
        BigDecimal remaining = target.subtract(current);
        if (remaining.compareTo(BigDecimal.ZERO) < 0) {
            remaining = BigDecimal.ZERO;
        }

        BigDecimal percentageCompleted = BigDecimal.ZERO;
        if (target.compareTo(BigDecimal.ZERO) > 0) {
            percentageCompleted = current.divide(target, 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100))
                    .setScale(2, RoundingMode.HALF_UP);
        }

        long daysRemaining = 0;
        if (goal.getTargetDate() != null) {
            LocalDate today = LocalDate.now();
            if (goal.getTargetDate().isAfter(today)) {
                daysRemaining = ChronoUnit.DAYS.between(today, goal.getTargetDate());
            }
        }

        int contributionCount = goal.getContributions() != null ? goal.getContributions().size() : 0;

        return SavingsGoalResponse.builder()
                .id(goal.getId())
                .name(goal.getName())
                .targetAmount(target.setScale(2, RoundingMode.HALF_UP))
                .currentAmount(current.setScale(2, RoundingMode.HALF_UP))
                .remainingAmount(remaining.setScale(2, RoundingMode.HALF_UP))
                .percentageCompleted(percentageCompleted)
                .targetDate(goal.getTargetDate())
                .status(goal.getStatus())
                .daysRemaining(daysRemaining)
                .contributionCount(contributionCount)
                .createdAt(goal.getCreatedAt())
                .updatedAt(goal.getUpdatedAt())
                .build();
    }

    public GoalContributionResponse toContributionResponse(GoalContribution contribution) {
        if (contribution == null) {
            return null;
        }

        return GoalContributionResponse.builder()
                .id(contribution.getId())
                .goalId(contribution.getGoal() != null ? contribution.getGoal().getId() : null)
                .goalName(contribution.getGoal() != null ? contribution.getGoal().getName() : null)
                .transactionId(contribution.getTransaction() != null ? contribution.getTransaction().getId() : null)
                .amount(contribution.getAmount() != null ? contribution.getAmount().setScale(2, RoundingMode.HALF_UP) : BigDecimal.ZERO)
                .contributionDate(contribution.getContributionDate())
                .notes(contribution.getNotes())
                .createdAt(contribution.getCreatedAt())
                .build();
    }
}
