package com.fintrack.mapper;

import com.fintrack.dto.response.BudgetResponse;
import com.fintrack.entity.Budget;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
public class BudgetMapper {

    public BudgetResponse toResponse(Budget budget, BigDecimal spentAmount) {
        if (budget == null) {
            return null;
        }

        BigDecimal spent = spentAmount != null ? spentAmount : BigDecimal.ZERO;
        BigDecimal budgetAmount = budget.getAmount() != null ? budget.getAmount() : BigDecimal.ZERO;
        BigDecimal remaining = budgetAmount.subtract(spent);

        BigDecimal percentageUsed = BigDecimal.ZERO;
        if (budgetAmount.compareTo(BigDecimal.ZERO) > 0) {
            percentageUsed = spent.divide(budgetAmount, 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100))
                    .setScale(2, RoundingMode.HALF_UP);
        }

        boolean isExceeded = spent.compareTo(budgetAmount) > 0;
        boolean isThresholdReached = percentageUsed.compareTo(BigDecimal.valueOf(budget.getAlertThresholdPercentage())) >= 0;

        return BudgetResponse.builder()
                .id(budget.getId())
                .categoryId(budget.getCategory() != null ? budget.getCategory().getId() : null)
                .categoryName(budget.getCategory() != null ? budget.getCategory().getName() : null)
                .categoryColor(budget.getCategory() != null ? budget.getCategory().getColorHex() : null)
                .categoryIcon(budget.getCategory() != null ? budget.getCategory().getIcon() : null)
                .periodMonth(budget.getPeriodMonth())
                .periodYear(budget.getPeriodYear())
                .budgetAmount(budgetAmount.setScale(2, RoundingMode.HALF_UP))
                .spentAmount(spent.setScale(2, RoundingMode.HALF_UP))
                .remainingAmount(remaining.setScale(2, RoundingMode.HALF_UP))
                .percentageUsed(percentageUsed)
                .alertThresholdPercentage(budget.getAlertThresholdPercentage())
                .isExceeded(isExceeded)
                .isThresholdReached(isThresholdReached)
                .isActive(budget.isActive())
                .createdAt(budget.getCreatedAt())
                .build();
    }
}
