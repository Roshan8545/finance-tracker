package com.fintrack.service.impl;

import com.fintrack.dto.response.*;
import com.fintrack.entity.Budget;
import com.fintrack.entity.SavingsGoal;
import com.fintrack.entity.Transaction;
import com.fintrack.entity.enums.GoalStatus;
import com.fintrack.entity.enums.TransactionType;
import com.fintrack.mapper.TransactionMapper;
import com.fintrack.repository.AccountRepository;
import com.fintrack.repository.BudgetRepository;
import com.fintrack.repository.SavingsGoalRepository;
import com.fintrack.repository.TransactionRepository;
import com.fintrack.service.AnalyticsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class AnalyticsServiceImpl implements AnalyticsService {

    private static final Logger log = LoggerFactory.getLogger(AnalyticsServiceImpl.class);

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final BudgetRepository budgetRepository;
    private final SavingsGoalRepository savingsGoalRepository;
    private final TransactionMapper transactionMapper;

    public AnalyticsServiceImpl(AccountRepository accountRepository,
                                TransactionRepository transactionRepository,
                                BudgetRepository budgetRepository,
                                SavingsGoalRepository savingsGoalRepository,
                                TransactionMapper transactionMapper) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
        this.budgetRepository = budgetRepository;
        this.savingsGoalRepository = savingsGoalRepository;
        this.transactionMapper = transactionMapper;
    }

    @Override
    public DashboardSummaryResponse getDashboardSummary(UUID userId) {
        log.info("Computing dashboard summary metrics for user {}", userId);

        BigDecimal totalAssets = accountRepository.sumTotalAssets(userId);
        BigDecimal totalLiabilities = accountRepository.sumTotalLiabilities(userId);
        BigDecimal netWorth = totalAssets.subtract(totalLiabilities);

        LocalDate now = LocalDate.now();
        YearMonth currentYm = YearMonth.from(now);
        YearMonth prevYm = currentYm.minusMonths(1);

        Instant currentStart = getStartOfMonth(currentYm);
        Instant currentEnd = getEndOfMonth(currentYm);
        Instant prevStart = getStartOfMonth(prevYm);
        Instant prevEnd = getEndOfMonth(prevYm);

        BigDecimal currentMonthIncome = transactionRepository.sumAmountByTypeAndDateRange(userId, TransactionType.INCOME, currentStart, currentEnd);
        BigDecimal currentMonthExpenses = transactionRepository.sumAmountByTypeAndDateRange(userId, TransactionType.EXPENSE, currentStart, currentEnd);
        BigDecimal prevMonthIncome = transactionRepository.sumAmountByTypeAndDateRange(userId, TransactionType.INCOME, prevStart, prevEnd);
        BigDecimal prevMonthExpenses = transactionRepository.sumAmountByTypeAndDateRange(userId, TransactionType.EXPENSE, prevStart, prevEnd);

        BigDecimal incomeGrowth = calculatePercentageChange(prevMonthIncome, currentMonthIncome);
        BigDecimal expenseGrowth = calculatePercentageChange(prevMonthExpenses, currentMonthExpenses);

        BigDecimal savingsRate = BigDecimal.ZERO;
        if (currentMonthIncome.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal netSaved = currentMonthIncome.subtract(currentMonthExpenses);
            if (netSaved.compareTo(BigDecimal.ZERO) > 0) {
                savingsRate = netSaved.divide(currentMonthIncome, 4, RoundingMode.HALF_UP)
                        .multiply(BigDecimal.valueOf(100))
                        .setScale(2, RoundingMode.HALF_UP);
            }
        }

        Page<Transaction> recentPage = transactionRepository.findAllByUserIdOrderByTransactionDateDesc(userId, PageRequest.of(0, 5));
        List<TransactionResponse> recentTransactions = recentPage.getContent().stream()
                .map(transactionMapper::toResponse)
                .collect(Collectors.toList());

        List<Budget> currentBudgets = budgetRepository.findAllByUserIdAndPeriodMonthAndPeriodYear(userId, currentYm.getMonthValue(), currentYm.getYear());
        int activeBudgets = currentBudgets.size();
        int exceededBudgets = 0;
        for (Budget b : currentBudgets) {
            BigDecimal spent = transactionRepository.sumExpensesByCategoryAndDateRange(userId, b.getCategory().getId(), currentStart, currentEnd);
            if (spent != null && spent.compareTo(b.getAmount()) > 0) {
                exceededBudgets++;
            }
        }

        List<SavingsGoal> activeGoals = savingsGoalRepository.findAllByUserIdAndStatusOrderByTargetDateAsc(userId, GoalStatus.IN_PROGRESS);
        int activeGoalsCount = activeGoals.size();
        BigDecimal totalGoalTarget = activeGoals.stream()
                .map(SavingsGoal::getTargetAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalGoalCurrent = activeGoals.stream()
                .map(SavingsGoal::getCurrentAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return DashboardSummaryResponse.builder()
                .netWorth(netWorth.setScale(2, RoundingMode.HALF_UP))
                .totalAssets(totalAssets.setScale(2, RoundingMode.HALF_UP))
                .totalLiabilities(totalLiabilities.setScale(2, RoundingMode.HALF_UP))
                .currentMonthIncome(currentMonthIncome.setScale(2, RoundingMode.HALF_UP))
                .currentMonthExpenses(currentMonthExpenses.setScale(2, RoundingMode.HALF_UP))
                .previousMonthIncome(prevMonthIncome.setScale(2, RoundingMode.HALF_UP))
                .previousMonthExpenses(prevMonthExpenses.setScale(2, RoundingMode.HALF_UP))
                .incomeGrowthPercentage(incomeGrowth)
                .expenseGrowthPercentage(expenseGrowth)
                .savingsRate(savingsRate)
                .recentTransactions(recentTransactions)
                .activeBudgetCount(activeBudgets)
                .exceededBudgetCount(exceededBudgets)
                .activeGoalsCount(activeGoalsCount)
                .totalSavingsGoalTarget(totalGoalTarget.setScale(2, RoundingMode.HALF_UP))
                .totalSavingsGoalCurrent(totalGoalCurrent.setScale(2, RoundingMode.HALF_UP))
                .build();
    }

    @Override
    public List<CashFlowMonthlyResponse> getCashFlowHistory(UUID userId, int months) {
        int count = months > 0 && months <= 24 ? months : 6;
        log.info("Fetching cash flow history for user {} over last {} months", userId, count);

        List<CashFlowMonthlyResponse> history = new ArrayList<>();
        YearMonth current = YearMonth.now();

        DateTimeFormatter periodFormatter = DateTimeFormatter.ofPattern("yyyy-MM");

        for (int i = count - 1; i >= 0; i--) {
            YearMonth targetMonth = current.minusMonths(i);
            Instant start = getStartOfMonth(targetMonth);
            Instant end = getEndOfMonth(targetMonth);

            BigDecimal income = transactionRepository.sumAmountByTypeAndDateRange(userId, TransactionType.INCOME, start, end);
            BigDecimal expense = transactionRepository.sumAmountByTypeAndDateRange(userId, TransactionType.EXPENSE, start, end);
            BigDecimal netSavings = income.subtract(expense);

            BigDecimal savingsRate = BigDecimal.ZERO;
            if (income.compareTo(BigDecimal.ZERO) > 0 && netSavings.compareTo(BigDecimal.ZERO) > 0) {
                savingsRate = netSavings.divide(income, 4, RoundingMode.HALF_UP)
                        .multiply(BigDecimal.valueOf(100))
                        .setScale(2, RoundingMode.HALF_UP);
            }

            history.add(CashFlowMonthlyResponse.builder()
                    .period(targetMonth.format(periodFormatter))
                    .year(targetMonth.getYear())
                    .month(targetMonth.getMonthValue())
                    .income(income.setScale(2, RoundingMode.HALF_UP))
                    .expense(expense.setScale(2, RoundingMode.HALF_UP))
                    .netSavings(netSavings.setScale(2, RoundingMode.HALF_UP))
                    .savingsRate(savingsRate)
                    .build());
        }

        return history;
    }

    @Override
    public List<CategorySpendingResponse> getCategorySpendingBreakdown(UUID userId, Instant startDate, Instant endDate) {
        Instant start = startDate != null ? startDate : getStartOfMonth(YearMonth.now());
        Instant end = endDate != null ? endDate : getEndOfMonth(YearMonth.now());

        log.info("Fetching category spending breakdown for user {} between {} and {}", userId, start, end);

        List<Object[]> rows = transactionRepository.sumExpensesGroupedByCategory(userId, start, end);

        BigDecimal totalExpenses = rows.stream()
                .map(r -> (BigDecimal) r[4])
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        List<CategorySpendingResponse> responses = new ArrayList<>();
        for (Object[] row : rows) {
            UUID catId = (UUID) row[0];
            String catName = (String) row[1];
            String colorHex = (String) row[2];
            String icon = (String) row[3];
            BigDecimal amount = (BigDecimal) row[4];

            BigDecimal percentage = BigDecimal.ZERO;
            if (totalExpenses.compareTo(BigDecimal.ZERO) > 0) {
                percentage = amount.divide(totalExpenses, 4, RoundingMode.HALF_UP)
                        .multiply(BigDecimal.valueOf(100))
                        .setScale(2, RoundingMode.HALF_UP);
            }

            responses.add(CategorySpendingResponse.builder()
                    .categoryId(catId)
                    .categoryName(catName)
                    .colorHex(colorHex)
                    .icon(icon)
                    .amount(amount.setScale(2, RoundingMode.HALF_UP))
                    .percentageOfTotal(percentage)
                    .build());
        }

        return responses;
    }

    @Override
    public FinancialHealthScoreResponse getFinancialHealthScore(UUID userId) {
        log.info("Calculating financial health score for user {}", userId);

        YearMonth currentYm = YearMonth.now();
        Instant currentStart = getStartOfMonth(currentYm);
        Instant currentEnd = getEndOfMonth(currentYm);

        BigDecimal income = transactionRepository.sumAmountByTypeAndDateRange(userId, TransactionType.INCOME, currentStart, currentEnd);
        BigDecimal expenses = transactionRepository.sumAmountByTypeAndDateRange(userId, TransactionType.EXPENSE, currentStart, currentEnd);
        BigDecimal totalAssets = accountRepository.sumTotalAssets(userId);
        BigDecimal totalLiabilities = accountRepository.sumTotalLiabilities(userId);

        List<String> recommendations = new ArrayList<>();

        // 1. Savings Rate Score (0 - 25)
        int savingsScore = 0;
        if (income.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal savingsRatio = income.subtract(expenses).divide(income, 4, RoundingMode.HALF_UP);
            double rate = savingsRatio.doubleValue() * 100.0;
            if (rate >= 20.0) savingsScore = 25;
            else if (rate >= 15.0) savingsScore = 20;
            else if (rate >= 10.0) savingsScore = 15;
            else if (rate >= 5.0) savingsScore = 10;
            else if (rate > 0.0) savingsScore = 5;

            if (rate < 20.0) {
                recommendations.add("Boost your savings rate to at least 20% of your net income.");
            }
        } else {
            recommendations.add("Record your regular income sources to unlock personalized cash flow metrics.");
        }

        // 2. Budget Adherence Score (0 - 25)
        int budgetScore = 15; // default baseline if no budgets configured
        List<Budget> budgets = budgetRepository.findAllByUserIdAndPeriodMonthAndPeriodYear(userId, currentYm.getMonthValue(), currentYm.getYear());
        if (!budgets.isEmpty()) {
            int withinBudget = 0;
            for (Budget b : budgets) {
                BigDecimal spent = transactionRepository.sumExpensesByCategoryAndDateRange(userId, b.getCategory().getId(), currentStart, currentEnd);
                if (spent == null || spent.compareTo(b.getAmount()) <= 0) {
                    withinBudget++;
                }
            }
            double adherenceRatio = (double) withinBudget / budgets.size();
            budgetScore = (int) Math.round(adherenceRatio * 25.0);

            if (withinBudget < budgets.size()) {
                recommendations.add("Review exceeded category budgets and trim discretionary spending.");
            }
        } else {
            recommendations.add("Set monthly category budgets to monitor and control discretionary expenses.");
        }

        // 3. Debt-to-Asset Score (0 - 25)
        int debtScore = 25;
        if (totalAssets.compareTo(BigDecimal.ZERO) > 0) {
            double debtRatio = totalLiabilities.divide(totalAssets, 4, RoundingMode.HALF_UP).doubleValue();
            if (debtRatio == 0.0) debtScore = 25;
            else if (debtRatio <= 0.20) debtScore = 22;
            else if (debtRatio <= 0.40) debtScore = 18;
            else if (debtRatio <= 0.60) debtScore = 12;
            else if (debtRatio <= 0.80) debtScore = 8;
            else debtScore = 4;

            if (debtRatio > 0.30) {
                recommendations.add("Prioritize paying down high-interest liabilities and credit cards.");
            }
        } else if (totalLiabilities.compareTo(BigDecimal.ZERO) > 0) {
            debtScore = 5;
            recommendations.add("Focus on debt reduction to bring your overall liability burden down.");
        }

        // 4. Emergency Fund Score (0 - 25)
        int emergencyScore = 5;
        if (expenses.compareTo(BigDecimal.ZERO) > 0) {
            double monthsCovered = totalAssets.divide(expenses, 4, RoundingMode.HALF_UP).doubleValue();
            if (monthsCovered >= 6.0) emergencyScore = 25;
            else if (monthsCovered >= 3.0) emergencyScore = 20;
            else if (monthsCovered >= 1.0) emergencyScore = 12;
            else emergencyScore = 5;

            if (monthsCovered < 3.0) {
                recommendations.add("Build an emergency fund covering at least 3 to 6 months of essential living expenses.");
            }
        } else {
            if (totalAssets.compareTo(BigDecimal.valueOf(1000)) >= 0) {
                emergencyScore = 20;
            }
        }

        int overall = savingsScore + budgetScore + debtScore + emergencyScore;
        String rating;
        if (overall >= 80) rating = "EXCELLENT";
        else if (overall >= 65) rating = "GOOD";
        else if (overall >= 50) rating = "FAIR";
        else rating = "POOR";

        if (recommendations.isEmpty()) {
            recommendations.add("Keep up the great financial habits! Your financial health is in top shape.");
        }

        return FinancialHealthScoreResponse.builder()
                .overallScore(overall)
                .rating(rating)
                .savingsRateScore(savingsScore)
                .budgetAdherenceScore(budgetScore)
                .debtToAssetScore(debtScore)
                .emergencyFundScore(emergencyScore)
                .recommendations(recommendations)
                .build();
    }

    private Instant getStartOfMonth(YearMonth ym) {
        return ym.atDay(1).atStartOfDay(ZoneOffset.UTC).toInstant();
    }

    private Instant getEndOfMonth(YearMonth ym) {
        return ym.atEndOfMonth().atTime(LocalTime.MAX).atZone(ZoneOffset.UTC).toInstant();
    }

    private BigDecimal calculatePercentageChange(BigDecimal previous, BigDecimal current) {
        if (previous == null || previous.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        return current.subtract(previous)
                .divide(previous, 4, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100))
                .setScale(2, RoundingMode.HALF_UP);
    }
}
