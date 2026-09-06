package com.fintrack.service;

import com.fintrack.dto.request.RecurringTransactionRequest;
import com.fintrack.dto.response.RecurringTransactionResponse;
import com.fintrack.entity.Account;
import com.fintrack.entity.Category;
import com.fintrack.entity.RecurringTransaction;
import com.fintrack.entity.User;
import com.fintrack.entity.enums.AccountType;
import com.fintrack.entity.enums.CategoryType;
import com.fintrack.entity.enums.Frequency;
import com.fintrack.entity.enums.TransactionType;
import com.fintrack.mapper.RecurringTransactionMapper;
import com.fintrack.repository.*;
import com.fintrack.service.impl.RecurringTransactionServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("RecurringTransactionService Scheduler Engine Tests")
class RecurringTransactionServiceTest {

    @Mock
    private RecurringTransactionRepository recurringTransactionRepository;

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private NotificationRepository notificationRepository;

    private final RecurringTransactionMapper recurringTransactionMapper = new RecurringTransactionMapper();

    private RecurringTransactionServiceImpl recurringTransactionService;

    private User user;
    private UUID userId;
    private Account account;
    private UUID accountId;
    private Category category;
    private UUID categoryId;

    @BeforeEach
    void setUp() {
        recurringTransactionService = new RecurringTransactionServiceImpl(
                recurringTransactionRepository,
                accountRepository,
                categoryRepository,
                userRepository,
                transactionRepository,
                notificationRepository,
                recurringTransactionMapper
        );

        userId = UUID.randomUUID();
        user = User.builder()
                .email("subscriber@fintrack.com")
                .fullName("Sub Scriber")
                .build();
        user.setId(userId);

        accountId = UUID.randomUUID();
        account = Account.builder()
                .user(user)
                .name("Main Checking")
                .accountType(AccountType.BANK)
                .currency("USD")
                .currentBalance(BigDecimal.valueOf(1000.00))
                .build();
        account.setId(accountId);

        categoryId = UUID.randomUUID();
        category = Category.builder()
                .name("Subscriptions")
                .type(CategoryType.EXPENSE)
                .build();
        category.setId(categoryId);
    }

    @Test
    @DisplayName("Create recurring transaction schedule successfully")
    void createRecurringTransaction_Success() {
        RecurringTransactionRequest request = RecurringTransactionRequest.builder()
                .accountId(accountId)
                .categoryId(categoryId)
                .amount(BigDecimal.valueOf(14.99))
                .type(TransactionType.EXPENSE)
                .description("Streaming Service")
                .frequency(Frequency.MONTHLY)
                .startDate(LocalDate.now())
                .build();

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(accountRepository.findByIdAndUserId(accountId, userId)).thenReturn(Optional.of(account));
        when(categoryRepository.findById(categoryId)).thenReturn(Optional.of(category));
        when(recurringTransactionRepository.save(any(RecurringTransaction.class))).thenAnswer(inv -> {
            RecurringTransaction rt = inv.getArgument(0);
            rt.setId(UUID.randomUUID());
            return rt;
        });

        RecurringTransactionResponse response = recurringTransactionService.createRecurringTransaction(userId, request);

        assertNotNull(response);
        assertEquals("Streaming Service", response.getDescription());
        assertEquals(BigDecimal.valueOf(14.99).setScale(2), response.getAmount());
        assertEquals(Frequency.MONTHLY, response.getFrequency());
        assertEquals(LocalDate.now(), response.getNextRunDate());
        assertTrue(response.isActive());
    }

    @Test
    @DisplayName("Process due recurring transactions debits account and advances next run date")
    void processDueRecurringTransactions_DebitsAccountAndAdvancesDate() {
        LocalDate today = LocalDate.now();
        RecurringTransaction rt = RecurringTransaction.builder()
                .user(user)
                .account(account)
                .category(category)
                .amount(BigDecimal.valueOf(50.00))
                .type(TransactionType.EXPENSE)
                .description("Gym Membership")
                .frequency(Frequency.MONTHLY)
                .startDate(today.minusMonths(1))
                .nextRunDate(today)
                .isActive(true)
                .build();
        rt.setId(UUID.randomUUID());

        when(recurringTransactionRepository.findAllByNextRunDateLessThanEqualAndIsActiveTrue(today))
                .thenReturn(List.of(rt));

        int processed = recurringTransactionService.processDueRecurringTransactions();

        assertEquals(1, processed);
        // Account debited: 1000 - 50 = 950
        assertEquals(BigDecimal.valueOf(950.00), account.getCurrentBalance());
        // Next run date advanced by 1 month
        assertEquals(today.plusMonths(1), rt.getNextRunDate());
        assertNotNull(rt.getLastProcessedAt());

        verify(accountRepository).save(account);
        verify(transactionRepository).save(any());
        verify(recurringTransactionRepository).save(rt);
        verify(notificationRepository).save(any());
    }

    @Test
    @DisplayName("Process recurring transaction deactivates schedule when reaching end date")
    void processDueRecurringTransactions_ReachesEndDate_DeactivatesSchedule() {
        LocalDate today = LocalDate.now();
        LocalDate endDate = today.plusDays(5);

        RecurringTransaction rt = RecurringTransaction.builder()
                .user(user)
                .account(account)
                .amount(BigDecimal.valueOf(30.00))
                .type(TransactionType.EXPENSE)
                .description("Limited Subscription")
                .frequency(Frequency.MONTHLY)
                .startDate(today.minusMonths(1))
                .nextRunDate(today)
                .endDate(endDate) // next date (today + 1 month) is after end date!
                .isActive(true)
                .build();
        rt.setId(UUID.randomUUID());

        when(recurringTransactionRepository.findAllByNextRunDateLessThanEqualAndIsActiveTrue(today))
                .thenReturn(List.of(rt));

        int processed = recurringTransactionService.processDueRecurringTransactions();

        assertEquals(1, processed);
        assertFalse(rt.isActive()); // Should be marked inactive
        verify(recurringTransactionRepository).save(rt);
    }
}
