package com.fintrack.dto.response;

import java.math.BigDecimal;
import java.util.List;

public class DashboardSummaryResponse {

    private BigDecimal netWorth;
    private BigDecimal totalAssets;
    private BigDecimal totalLiabilities;
    private BigDecimal currentMonthIncome;
    private BigDecimal currentMonthExpenses;
    private BigDecimal previousMonthIncome;
    private BigDecimal previousMonthExpenses;
    private BigDecimal incomeGrowthPercentage;
    private BigDecimal expenseGrowthPercentage;
    private BigDecimal savingsRate;
    private List<TransactionResponse> recentTransactions;
    private int activeBudgetCount;
    private int exceededBudgetCount;
    private int activeGoalsCount;
    private BigDecimal totalSavingsGoalTarget;
    private BigDecimal totalSavingsGoalCurrent;

    public DashboardSummaryResponse() {
    }

    public DashboardSummaryResponse(BigDecimal netWorth, BigDecimal totalAssets, BigDecimal totalLiabilities,
                                    BigDecimal currentMonthIncome, BigDecimal currentMonthExpenses,
                                    BigDecimal previousMonthIncome, BigDecimal previousMonthExpenses,
                                    BigDecimal incomeGrowthPercentage, BigDecimal expenseGrowthPercentage,
                                    BigDecimal savingsRate, List<TransactionResponse> recentTransactions,
                                    int activeBudgetCount, int exceededBudgetCount, int activeGoalsCount,
                                    BigDecimal totalSavingsGoalTarget, BigDecimal totalSavingsGoalCurrent) {
        this.netWorth = netWorth;
        this.totalAssets = totalAssets;
        this.totalLiabilities = totalLiabilities;
        this.currentMonthIncome = currentMonthIncome;
        this.currentMonthExpenses = currentMonthExpenses;
        this.previousMonthIncome = previousMonthIncome;
        this.previousMonthExpenses = previousMonthExpenses;
        this.incomeGrowthPercentage = incomeGrowthPercentage;
        this.expenseGrowthPercentage = expenseGrowthPercentage;
        this.savingsRate = savingsRate;
        this.recentTransactions = recentTransactions;
        this.activeBudgetCount = activeBudgetCount;
        this.exceededBudgetCount = exceededBudgetCount;
        this.activeGoalsCount = activeGoalsCount;
        this.totalSavingsGoalTarget = totalSavingsGoalTarget;
        this.totalSavingsGoalCurrent = totalSavingsGoalCurrent;
    }

    public BigDecimal getNetWorth() { return netWorth; }
    public void setNetWorth(BigDecimal netWorth) { this.netWorth = netWorth; }

    public BigDecimal getTotalAssets() { return totalAssets; }
    public void setTotalAssets(BigDecimal totalAssets) { this.totalAssets = totalAssets; }

    public BigDecimal getTotalLiabilities() { return totalLiabilities; }
    public void setTotalLiabilities(BigDecimal totalLiabilities) { this.totalLiabilities = totalLiabilities; }

    public BigDecimal getCurrentMonthIncome() { return currentMonthIncome; }
    public void setCurrentMonthIncome(BigDecimal currentMonthIncome) { this.currentMonthIncome = currentMonthIncome; }

    public BigDecimal getCurrentMonthExpenses() { return currentMonthExpenses; }
    public void setCurrentMonthExpenses(BigDecimal currentMonthExpenses) { this.currentMonthExpenses = currentMonthExpenses; }

    public BigDecimal getPreviousMonthIncome() { return previousMonthIncome; }
    public void setPreviousMonthIncome(BigDecimal previousMonthIncome) { this.previousMonthIncome = previousMonthIncome; }

    public BigDecimal getPreviousMonthExpenses() { return previousMonthExpenses; }
    public void setPreviousMonthExpenses(BigDecimal previousMonthExpenses) { this.previousMonthExpenses = previousMonthExpenses; }

    public BigDecimal getIncomeGrowthPercentage() { return incomeGrowthPercentage; }
    public void setIncomeGrowthPercentage(BigDecimal incomeGrowthPercentage) { this.incomeGrowthPercentage = incomeGrowthPercentage; }

    public BigDecimal getExpenseGrowthPercentage() { return expenseGrowthPercentage; }
    public void setExpenseGrowthPercentage(BigDecimal expenseGrowthPercentage) { this.expenseGrowthPercentage = expenseGrowthPercentage; }

    public BigDecimal getSavingsRate() { return savingsRate; }
    public void setSavingsRate(BigDecimal savingsRate) { this.savingsRate = savingsRate; }

    public List<TransactionResponse> getRecentTransactions() { return recentTransactions; }
    public void setRecentTransactions(List<TransactionResponse> recentTransactions) { this.recentTransactions = recentTransactions; }

    public int getActiveBudgetCount() { return activeBudgetCount; }
    public void setActiveBudgetCount(int activeBudgetCount) { this.activeBudgetCount = activeBudgetCount; }

    public int getExceededBudgetCount() { return exceededBudgetCount; }
    public void setExceededBudgetCount(int exceededBudgetCount) { this.exceededBudgetCount = exceededBudgetCount; }

    public int getActiveGoalsCount() { return activeGoalsCount; }
    public void setActiveGoalsCount(int activeGoalsCount) { this.activeGoalsCount = activeGoalsCount; }

    public BigDecimal getTotalSavingsGoalTarget() { return totalSavingsGoalTarget; }
    public void setTotalSavingsGoalTarget(BigDecimal totalSavingsGoalTarget) { this.totalSavingsGoalTarget = totalSavingsGoalTarget; }

    public BigDecimal getTotalSavingsGoalCurrent() { return totalSavingsGoalCurrent; }
    public void setTotalSavingsGoalCurrent(BigDecimal totalSavingsGoalCurrent) { this.totalSavingsGoalCurrent = totalSavingsGoalCurrent; }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private BigDecimal netWorth;
        private BigDecimal totalAssets;
        private BigDecimal totalLiabilities;
        private BigDecimal currentMonthIncome;
        private BigDecimal currentMonthExpenses;
        private BigDecimal previousMonthIncome;
        private BigDecimal previousMonthExpenses;
        private BigDecimal incomeGrowthPercentage;
        private BigDecimal expenseGrowthPercentage;
        private BigDecimal savingsRate;
        private List<TransactionResponse> recentTransactions;
        private int activeBudgetCount;
        private int exceededBudgetCount;
        private int activeGoalsCount;
        private BigDecimal totalSavingsGoalTarget;
        private BigDecimal totalSavingsGoalCurrent;

        public Builder netWorth(BigDecimal netWorth) { this.netWorth = netWorth; return this; }
        public Builder totalAssets(BigDecimal totalAssets) { this.totalAssets = totalAssets; return this; }
        public Builder totalLiabilities(BigDecimal totalLiabilities) { this.totalLiabilities = totalLiabilities; return this; }
        public Builder currentMonthIncome(BigDecimal currentMonthIncome) { this.currentMonthIncome = currentMonthIncome; return this; }
        public Builder currentMonthExpenses(BigDecimal currentMonthExpenses) { this.currentMonthExpenses = currentMonthExpenses; return this; }
        public Builder previousMonthIncome(BigDecimal previousMonthIncome) { this.previousMonthIncome = previousMonthIncome; return this; }
        public Builder previousMonthExpenses(BigDecimal previousMonthExpenses) { this.previousMonthExpenses = previousMonthExpenses; return this; }
        public Builder incomeGrowthPercentage(BigDecimal incomeGrowthPercentage) { this.incomeGrowthPercentage = incomeGrowthPercentage; return this; }
        public Builder expenseGrowthPercentage(BigDecimal expenseGrowthPercentage) { this.expenseGrowthPercentage = expenseGrowthPercentage; return this; }
        public Builder savingsRate(BigDecimal savingsRate) { this.savingsRate = savingsRate; return this; }
        public Builder recentTransactions(List<TransactionResponse> recentTransactions) { this.recentTransactions = recentTransactions; return this; }
        public Builder activeBudgetCount(int activeBudgetCount) { this.activeBudgetCount = activeBudgetCount; return this; }
        public Builder exceededBudgetCount(int exceededBudgetCount) { this.exceededBudgetCount = exceededBudgetCount; return this; }
        public Builder activeGoalsCount(int activeGoalsCount) { this.activeGoalsCount = activeGoalsCount; return this; }
        public Builder totalSavingsGoalTarget(BigDecimal totalSavingsGoalTarget) { this.totalSavingsGoalTarget = totalSavingsGoalTarget; return this; }
        public Builder totalSavingsGoalCurrent(BigDecimal totalSavingsGoalCurrent) { this.totalSavingsGoalCurrent = totalSavingsGoalCurrent; return this; }

        public DashboardSummaryResponse build() {
            return new DashboardSummaryResponse(netWorth, totalAssets, totalLiabilities, currentMonthIncome,
                    currentMonthExpenses, previousMonthIncome, previousMonthExpenses, incomeGrowthPercentage,
                    expenseGrowthPercentage, savingsRate, recentTransactions, activeBudgetCount,
                    exceededBudgetCount, activeGoalsCount, totalSavingsGoalTarget, totalSavingsGoalCurrent);
        }
    }
}
