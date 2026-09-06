package com.fintrack.service;

import com.fintrack.dto.request.BudgetRequest;
import com.fintrack.dto.response.BudgetResponse;
import com.fintrack.entity.Budget;
import com.fintrack.entity.Category;
import com.fintrack.entity.User;
import com.fintrack.entity.enums.CategoryType;
import com.fintrack.exception.DuplicateResourceException;
import com.fintrack.mapper.BudgetMapper;
import com.fintrack.repository.BudgetRepository;
import com.fintrack.repository.CategoryRepository;
import com.fintrack.repository.NotificationRepository;
import com.fintrack.repository.TransactionRepository;
import com.fintrack.repository.UserRepository;
import com.fintrack.service.impl.BudgetServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("BudgetService Threshold & Alert Calculation Tests")
class BudgetServiceTest {

    @Mock
    private BudgetRepository budgetRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private NotificationRepository notificationRepository;

    private final BudgetMapper budgetMapper = new BudgetMapper();

    private BudgetServiceImpl budgetService;

    private User user;
    private UUID userId;
    private Category category;
    private UUID categoryId;

    @BeforeEach
    void setUp() {
        budgetService = new BudgetServiceImpl(
                budgetRepository,
                categoryRepository,
                userRepository,
                transactionRepository,
                notificationRepository,
                budgetMapper
        );

        userId = UUID.randomUUID();
        user = User.builder()
                .email("test@fintrack.com")
                .fullName("Finance Planner")
                .build();
        user.setId(userId);

        categoryId = UUID.randomUUID();
        category = Category.builder()
                .name("Groceries")
                .type(CategoryType.EXPENSE)
                .colorHex("#22C55E")
                .icon("shopping-cart")
                .build();
        category.setId(categoryId);
    }

    @Test
    @DisplayName("Create budget successfully and computes spent amount")
    void createBudget_Success() {
        BudgetRequest request = BudgetRequest.builder()
                .categoryId(categoryId)
                .amount(BigDecimal.valueOf(500.00))
                .periodMonth(9)
                .periodYear(2026)
                .alertThresholdPercentage(80)
                .build();

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(categoryRepository.findById(categoryId)).thenReturn(Optional.of(category));
        when(budgetRepository.existsByUserIdAndCategoryIdAndPeriodMonthAndPeriodYear(userId, categoryId, 9, 2026))
                .thenReturn(false);

        when(budgetRepository.save(any(Budget.class))).thenAnswer(invocation -> {
            Budget b = invocation.getArgument(0);
            b.setId(UUID.randomUUID());
            return b;
        });

        when(transactionRepository.sumExpensesByCategoryAndDateRange(eq(userId), eq(categoryId), any(Instant.class), any(Instant.class)))
                .thenReturn(BigDecimal.valueOf(250.00));

        BudgetResponse response = budgetService.createBudget(userId, request);

        assertNotNull(response);
        assertEquals(BigDecimal.valueOf(500.00).setScale(2), response.getBudgetAmount());
        assertEquals(BigDecimal.valueOf(250.00).setScale(2), response.getSpentAmount());
        assertEquals(BigDecimal.valueOf(250.00).setScale(2), response.getRemainingAmount());
        assertEquals(BigDecimal.valueOf(50.00).setScale(2), response.getPercentageUsed());
        assertFalse(response.isExceeded());
        assertFalse(response.isThresholdReached());
    }

    @Test
    @DisplayName("Create budget throws DuplicateResourceException when budget exists")
    void createBudget_Duplicate_ThrowsException() {
        BudgetRequest request = BudgetRequest.builder()
                .categoryId(categoryId)
                .amount(BigDecimal.valueOf(500.00))
                .periodMonth(9)
                .periodYear(2026)
                .build();

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(categoryRepository.findById(categoryId)).thenReturn(Optional.of(category));
        when(budgetRepository.existsByUserIdAndCategoryIdAndPeriodMonthAndPeriodYear(userId, categoryId, 9, 2026))
                .thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> budgetService.createBudget(userId, request));
        verify(budgetRepository, never()).save(any());
    }

    @Test
    @DisplayName("Get budgets flags 80% threshold reached and 100% exceeded correctly")
    void getBudgets_ThresholdAndExceededFlags() {
        Budget budgetExceeded = Budget.builder()
                .user(user)
                .category(category)
                .amount(BigDecimal.valueOf(100.00))
                .periodMonth(9)
                .periodYear(2026)
                .alertThresholdPercentage(80)
                .isActive(true)
                .build();
        budgetExceeded.setId(UUID.randomUUID());

        when(budgetRepository.findAllByUserIdAndPeriodMonthAndPeriodYear(userId, 9, 2026))
                .thenReturn(List.of(budgetExceeded));
        when(transactionRepository.sumExpensesByCategoryAndDateRange(eq(userId), eq(categoryId), any(Instant.class), any(Instant.class)))
                .thenReturn(BigDecimal.valueOf(120.00));

        List<BudgetResponse> responses = budgetService.getBudgets(userId, 9, 2026);

        assertEquals(1, responses.size());
        BudgetResponse r = responses.get(0);
        assertTrue(r.isExceeded());
        assertTrue(r.isThresholdReached());
        assertEquals(BigDecimal.valueOf(120.00).setScale(2), r.getPercentageUsed());
        assertEquals(BigDecimal.valueOf(-20.00).setScale(2), r.getRemainingAmount());
    }

    @Test
    @DisplayName("Delete budget successfully")
    void deleteBudget_Success() {
        UUID budgetId = UUID.randomUUID();
        Budget budget = Budget.builder()
                .user(user)
                .category(category)
                .amount(BigDecimal.valueOf(200))
                .periodMonth(9)
                .periodYear(2026)
                .build();
        budget.setId(budgetId);

        when(budgetRepository.findByIdAndUserId(budgetId, userId)).thenReturn(Optional.of(budget));

        budgetService.deleteBudget(userId, budgetId);

        verify(budgetRepository).delete(budget);
    }
}
