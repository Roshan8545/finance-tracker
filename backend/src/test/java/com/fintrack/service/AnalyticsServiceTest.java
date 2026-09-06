package com.fintrack.service;

import com.fintrack.dto.response.CashFlowMonthlyResponse;
import com.fintrack.dto.response.CategorySpendingResponse;
import com.fintrack.dto.response.DashboardSummaryResponse;
import com.fintrack.dto.response.FinancialHealthScoreResponse;
import com.fintrack.entity.Account;
import com.fintrack.entity.Category;
import com.fintrack.entity.Transaction;
import com.fintrack.entity.User;
import com.fintrack.entity.enums.AccountType;
import com.fintrack.entity.enums.CategoryType;
import com.fintrack.entity.enums.PaymentMethod;
import com.fintrack.entity.enums.TransactionType;
import com.fintrack.mapper.TransactionMapper;
import com.fintrack.repository.AccountRepository;
import com.fintrack.repository.BudgetRepository;
import com.fintrack.repository.SavingsGoalRepository;
import com.fintrack.repository.TransactionRepository;
import com.fintrack.service.impl.AnalyticsServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("AnalyticsService Financial Aggregation & Health Score Tests")
class AnalyticsServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private BudgetRepository budgetRepository;

    @Mock
    private SavingsGoalRepository savingsGoalRepository;

    private final TransactionMapper transactionMapper = new TransactionMapper();

    private AnalyticsServiceImpl analyticsService;

    private UUID userId;

    @BeforeEach
    void setUp() {
        analyticsService = new AnalyticsServiceImpl(
                accountRepository,
                transactionRepository,
                budgetRepository,
                savingsGoalRepository,
                transactionMapper
        );

        userId = UUID.randomUUID();
    }

    @Test
    @DisplayName("Get dashboard summary calculates net worth, cash flow and savings rate")
    void getDashboardSummary_Success() {
        when(accountRepository.sumTotalAssets(userId)).thenReturn(BigDecimal.valueOf(15000.00));
        when(accountRepository.sumTotalLiabilities(userId)).thenReturn(BigDecimal.valueOf(3000.00));

        // Current month
        when(transactionRepository.sumAmountByTypeAndDateRange(eq(userId), eq(TransactionType.INCOME), any(Instant.class), any(Instant.class)))
                .thenReturn(BigDecimal.valueOf(5000.00));
        when(transactionRepository.sumAmountByTypeAndDateRange(eq(userId), eq(TransactionType.EXPENSE), any(Instant.class), any(Instant.class)))
                .thenReturn(BigDecimal.valueOf(3000.00));

        when(transactionRepository.findAllByUserIdOrderByTransactionDateDesc(eq(userId), any(PageRequest.class)))
                .thenReturn(new PageImpl<>(Collections.emptyList()));
        when(budgetRepository.findAllByUserIdAndPeriodMonthAndPeriodYear(eq(userId), any(Integer.class), any(Integer.class)))
                .thenReturn(Collections.emptyList());
        when(savingsGoalRepository.findAllByUserIdAndStatusOrderByTargetDateAsc(eq(userId), any()))
                .thenReturn(Collections.emptyList());

        DashboardSummaryResponse response = analyticsService.getDashboardSummary(userId);

        assertNotNull(response);
        assertEquals(0, BigDecimal.valueOf(12000.00).compareTo(response.getNetWorth()));
        assertEquals(0, BigDecimal.valueOf(15000.00).compareTo(response.getTotalAssets()));
        assertEquals(0, BigDecimal.valueOf(3000.00).compareTo(response.getTotalLiabilities()));
        assertEquals(0, BigDecimal.valueOf(5000.00).compareTo(response.getCurrentMonthIncome()));
        assertEquals(0, BigDecimal.valueOf(3000.00).compareTo(response.getCurrentMonthExpenses()));
        // (5000 - 3000) / 5000 * 100 = 40.00%
        assertEquals(0, BigDecimal.valueOf(40.00).compareTo(response.getSavingsRate()));
    }

    @Test
    @DisplayName("Get cash flow history returns monthly breakdown")
    void getCashFlowHistory_Success() {
        when(transactionRepository.sumAmountByTypeAndDateRange(eq(userId), eq(TransactionType.INCOME), any(Instant.class), any(Instant.class)))
                .thenReturn(BigDecimal.valueOf(4000.00));
        when(transactionRepository.sumAmountByTypeAndDateRange(eq(userId), eq(TransactionType.EXPENSE), any(Instant.class), any(Instant.class)))
                .thenReturn(BigDecimal.valueOf(2500.00));

        List<CashFlowMonthlyResponse> history = analyticsService.getCashFlowHistory(userId, 6);

        assertNotNull(history);
        assertEquals(6, history.size());
        CashFlowMonthlyResponse first = history.get(0);
        assertEquals(0, BigDecimal.valueOf(4000.00).compareTo(first.getIncome()));
        assertEquals(0, BigDecimal.valueOf(2500.00).compareTo(first.getExpense()));
        assertEquals(0, BigDecimal.valueOf(1500.00).compareTo(first.getNetSavings()));
    }

    @Test
    @DisplayName("Get category spending breakdown computes percentage distribution")
    void getCategorySpendingBreakdown_CalculatesPercentages() {
        UUID cat1Id = UUID.randomUUID();
        UUID cat2Id = UUID.randomUUID();

        Object[] row1 = new Object[]{cat1Id, "Groceries", "#22C55E", "shopping-cart", BigDecimal.valueOf(300.00)};
        Object[] row2 = new Object[]{cat2Id, "Housing", "#3B82F6", "home", BigDecimal.valueOf(700.00)};

        when(transactionRepository.sumExpensesGroupedByCategory(eq(userId), any(Instant.class), any(Instant.class)))
                .thenReturn(List.of(row1, row2));

        List<CategorySpendingResponse> breakdown = analyticsService.getCategorySpendingBreakdown(userId, null, null);

        assertNotNull(breakdown);
        assertEquals(2, breakdown.size());
        assertEquals("Groceries", breakdown.get(0).getCategoryName());
        assertEquals(0, BigDecimal.valueOf(30.00).compareTo(breakdown.get(0).getPercentageOfTotal()));

        assertEquals("Housing", breakdown.get(1).getCategoryName());
        assertEquals(0, BigDecimal.valueOf(70.00).compareTo(breakdown.get(1).getPercentageOfTotal()));
    }

    @Test
    @DisplayName("Financial health score computes pillar breakdown and rating")
    void getFinancialHealthScore_EvaluatesPillars() {
        // 5000 income, 3000 expense -> 40% savings rate (25 pts)
        when(transactionRepository.sumAmountByTypeAndDateRange(eq(userId), eq(TransactionType.INCOME), any(Instant.class), any(Instant.class)))
                .thenReturn(BigDecimal.valueOf(5000.00));
        when(transactionRepository.sumAmountByTypeAndDateRange(eq(userId), eq(TransactionType.EXPENSE), any(Instant.class), any(Instant.class)))
                .thenReturn(BigDecimal.valueOf(3000.00));

        // 20000 assets, 2000 liabilities -> 10% debt ratio (22 pts)
        // 20000 assets / 3000 monthly expenses = 6.66 months emergency fund (25 pts)
        when(accountRepository.sumTotalAssets(userId)).thenReturn(BigDecimal.valueOf(20000.00));
        when(accountRepository.sumTotalLiabilities(userId)).thenReturn(BigDecimal.valueOf(2000.00));
        when(budgetRepository.findAllByUserIdAndPeriodMonthAndPeriodYear(eq(userId), any(Integer.class), any(Integer.class)))
                .thenReturn(Collections.emptyList()); // default budget baseline: 15 pts

        FinancialHealthScoreResponse score = analyticsService.getFinancialHealthScore(userId);

        assertNotNull(score);
        assertEquals(25, score.getSavingsRateScore());
        assertEquals(15, score.getBudgetAdherenceScore());
        assertEquals(22, score.getDebtToAssetScore());
        assertEquals(25, score.getEmergencyFundScore());
        assertEquals(87, score.getOverallScore());
        assertEquals("EXCELLENT", score.getRating());
        assertFalse(score.getRecommendations().isEmpty());
    }
}
