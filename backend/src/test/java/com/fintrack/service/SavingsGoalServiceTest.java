package com.fintrack.service;

import com.fintrack.dto.request.GoalContributionRequest;
import com.fintrack.dto.request.SavingsGoalRequest;
import com.fintrack.dto.response.GoalContributionResponse;
import com.fintrack.dto.response.SavingsGoalResponse;
import com.fintrack.entity.Account;
import com.fintrack.entity.GoalContribution;
import com.fintrack.entity.SavingsGoal;
import com.fintrack.entity.User;
import com.fintrack.entity.enums.AccountType;
import com.fintrack.entity.enums.GoalStatus;
import com.fintrack.exception.BadRequestException;
import com.fintrack.mapper.SavingsGoalMapper;
import com.fintrack.repository.AccountRepository;
import com.fintrack.repository.GoalContributionRepository;
import com.fintrack.repository.NotificationRepository;
import com.fintrack.repository.SavingsGoalRepository;
import com.fintrack.repository.TransactionRepository;
import com.fintrack.repository.UserRepository;
import com.fintrack.service.impl.SavingsGoalServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("SavingsGoalService Progress & Contribution Tests")
class SavingsGoalServiceTest {

    @Mock
    private SavingsGoalRepository savingsGoalRepository;

    @Mock
    private GoalContributionRepository goalContributionRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private NotificationRepository notificationRepository;

    private final SavingsGoalMapper savingsGoalMapper = new SavingsGoalMapper();

    private SavingsGoalServiceImpl savingsGoalService;

    private User user;
    private UUID userId;
    private SavingsGoal goal;
    private UUID goalId;

    @BeforeEach
    void setUp() {
        savingsGoalService = new SavingsGoalServiceImpl(
                savingsGoalRepository,
                goalContributionRepository,
                userRepository,
                accountRepository,
                transactionRepository,
                notificationRepository,
                savingsGoalMapper
        );

        userId = UUID.randomUUID();
        user = User.builder()
                .email("saver@fintrack.com")
                .fullName("Smart Saver")
                .build();
        user.setId(userId);

        goalId = UUID.randomUUID();
        goal = SavingsGoal.builder()
                .user(user)
                .name("Emergency Fund")
                .targetAmount(BigDecimal.valueOf(1000.00))
                .currentAmount(BigDecimal.valueOf(400.00))
                .targetDate(LocalDate.now().plusMonths(6))
                .status(GoalStatus.IN_PROGRESS)
                .build();
        goal.setId(goalId);
    }

    @Test
    @DisplayName("Create savings goal successfully")
    void createGoal_Success() {
        SavingsGoalRequest request = SavingsGoalRequest.builder()
                .name("New Car")
                .targetAmount(BigDecimal.valueOf(5000.00))
                .targetDate(LocalDate.now().plusYears(1))
                .build();

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(savingsGoalRepository.save(any(SavingsGoal.class))).thenAnswer(invocation -> {
            SavingsGoal g = invocation.getArgument(0);
            g.setId(UUID.randomUUID());
            return g;
        });

        SavingsGoalResponse response = savingsGoalService.createGoal(userId, request);

        assertNotNull(response);
        assertEquals("New Car", response.getName());
        assertEquals(BigDecimal.valueOf(5000.00).setScale(2), response.getTargetAmount());
        assertEquals(BigDecimal.ZERO.setScale(2), response.getCurrentAmount());
        assertEquals(GoalStatus.IN_PROGRESS, response.getStatus());
    }

    @Test
    @DisplayName("Add contribution without account updates goal progress")
    void addContribution_WithoutAccount_UpdatesCurrentAmount() {
        GoalContributionRequest request = GoalContributionRequest.builder()
                .amount(BigDecimal.valueOf(200.00))
                .notes("Cash deposit")
                .build();

        when(savingsGoalRepository.findByIdAndUserId(goalId, userId)).thenReturn(Optional.of(goal));
        when(goalContributionRepository.save(any(GoalContribution.class))).thenAnswer(inv -> {
            GoalContribution gc = inv.getArgument(0);
            gc.setId(UUID.randomUUID());
            return gc;
        });

        GoalContributionResponse response = savingsGoalService.addContribution(userId, goalId, request);

        assertNotNull(response);
        assertEquals(BigDecimal.valueOf(200.00).setScale(2), response.getAmount());
        assertEquals(0, BigDecimal.valueOf(600.00).compareTo(goal.getCurrentAmount()));
        assertEquals(GoalStatus.IN_PROGRESS, goal.getStatus());
        verify(savingsGoalRepository).save(goal);
    }

    @Test
    @DisplayName("Add contribution debits account and triggers goal completion")
    void addContribution_WithAccount_DebitsAccountAndCompletesGoal() {
        UUID accountId = UUID.randomUUID();
        Account account = Account.builder()
                .user(user)
                .name("Checking")
                .accountType(AccountType.BANK)
                .currency("USD")
                .currentBalance(BigDecimal.valueOf(1500.00))
                .build();
        account.setId(accountId);

        GoalContributionRequest request = GoalContributionRequest.builder()
                .amount(BigDecimal.valueOf(600.00))
                .accountId(accountId)
                .notes("Final milestone push")
                .build();

        when(savingsGoalRepository.findByIdAndUserId(goalId, userId)).thenReturn(Optional.of(goal));
        when(accountRepository.findByIdAndUserId(accountId, userId)).thenReturn(Optional.of(account));
        when(transactionRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(goalContributionRepository.save(any(GoalContribution.class))).thenAnswer(inv -> {
            GoalContribution gc = inv.getArgument(0);
            gc.setId(UUID.randomUUID());
            return gc;
        });

        GoalContributionResponse response = savingsGoalService.addContribution(userId, goalId, request);

        assertNotNull(response);
        // Account debited: 1500 - 600 = 900
        assertEquals(0, BigDecimal.valueOf(900.00).compareTo(account.getCurrentBalance()));
        // Goal reached: 400 + 600 = 1000 >= 1000
        assertEquals(0, BigDecimal.valueOf(1000.00).compareTo(goal.getCurrentAmount()));
        assertEquals(GoalStatus.COMPLETED, goal.getStatus());

        verify(notificationRepository).save(any());
        verify(savingsGoalRepository).save(goal);
    }

    @Test
    @DisplayName("Add contribution throws BadRequestException on insufficient funds")
    void addContribution_InsufficientBalance_ThrowsBadRequestException() {
        UUID accountId = UUID.randomUUID();
        Account account = Account.builder()
                .user(user)
                .name("Empty Account")
                .currentBalance(BigDecimal.valueOf(50.00))
                .build();
        account.setId(accountId);

        GoalContributionRequest request = GoalContributionRequest.builder()
                .amount(BigDecimal.valueOf(100.00))
                .accountId(accountId)
                .build();

        when(savingsGoalRepository.findByIdAndUserId(goalId, userId)).thenReturn(Optional.of(goal));
        when(accountRepository.findByIdAndUserId(accountId, userId)).thenReturn(Optional.of(account));

        assertThrows(BadRequestException.class, () -> savingsGoalService.addContribution(userId, goalId, request));
        verify(goalContributionRepository, never()).save(any());
    }
}
