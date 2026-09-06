package com.fintrack.service.impl;

import com.fintrack.dto.request.GoalContributionRequest;
import com.fintrack.dto.request.SavingsGoalRequest;
import com.fintrack.dto.response.GoalContributionResponse;
import com.fintrack.dto.response.SavingsGoalResponse;
import com.fintrack.entity.*;
import com.fintrack.entity.enums.GoalStatus;
import com.fintrack.entity.enums.NotificationType;
import com.fintrack.entity.enums.PaymentMethod;
import com.fintrack.entity.enums.TransactionType;
import com.fintrack.exception.BadRequestException;
import com.fintrack.exception.ResourceNotFoundException;
import com.fintrack.mapper.SavingsGoalMapper;
import com.fintrack.repository.*;
import com.fintrack.service.SavingsGoalService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class SavingsGoalServiceImpl implements SavingsGoalService {

    private static final Logger log = LoggerFactory.getLogger(SavingsGoalServiceImpl.class);

    private final SavingsGoalRepository savingsGoalRepository;
    private final GoalContributionRepository goalContributionRepository;
    private final UserRepository userRepository;
    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final NotificationRepository notificationRepository;
    private final SavingsGoalMapper savingsGoalMapper;

    public SavingsGoalServiceImpl(SavingsGoalRepository savingsGoalRepository,
                                  GoalContributionRepository goalContributionRepository,
                                  UserRepository userRepository,
                                  AccountRepository accountRepository,
                                  TransactionRepository transactionRepository,
                                  NotificationRepository notificationRepository,
                                  SavingsGoalMapper savingsGoalMapper) {
        this.savingsGoalRepository = savingsGoalRepository;
        this.goalContributionRepository = goalContributionRepository;
        this.userRepository = userRepository;
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
        this.notificationRepository = notificationRepository;
        this.savingsGoalMapper = savingsGoalMapper;
    }

    @Override
    public SavingsGoalResponse createGoal(UUID userId, SavingsGoalRequest request) {
        log.info("Creating savings goal '{}' for user {}", request.getName(), userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        SavingsGoal goal = SavingsGoal.builder()
                .user(user)
                .name(request.getName().trim())
                .targetAmount(request.getTargetAmount().setScale(4, RoundingMode.HALF_UP))
                .currentAmount(BigDecimal.ZERO)
                .targetDate(request.getTargetDate())
                .status(GoalStatus.IN_PROGRESS)
                .build();

        SavingsGoal savedGoal = savingsGoalRepository.save(goal);
        return savingsGoalMapper.toResponse(savedGoal);
    }

    @Override
    public SavingsGoalResponse updateGoal(UUID userId, UUID goalId, SavingsGoalRequest request) {
        log.info("Updating savings goal {} for user {}", goalId, userId);

        SavingsGoal goal = savingsGoalRepository.findByIdAndUserId(goalId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Savings goal not found with id: " + goalId));

        goal.setName(request.getName().trim());
        goal.setTargetAmount(request.getTargetAmount().setScale(4, RoundingMode.HALF_UP));
        goal.setTargetDate(request.getTargetDate());

        // Check if goal is already completed with new target
        if (goal.getCurrentAmount().compareTo(goal.getTargetAmount()) >= 0) {
            goal.setStatus(GoalStatus.COMPLETED);
        } else if (goal.getStatus() == GoalStatus.COMPLETED && goal.getCurrentAmount().compareTo(goal.getTargetAmount()) < 0) {
            goal.setStatus(GoalStatus.IN_PROGRESS);
        }

        SavingsGoal updatedGoal = savingsGoalRepository.save(goal);
        return savingsGoalMapper.toResponse(updatedGoal);
    }

    @Override
    @Transactional(readOnly = true)
    public SavingsGoalResponse getGoalById(UUID userId, UUID goalId) {
        SavingsGoal goal = savingsGoalRepository.findByIdAndUserId(goalId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Savings goal not found with id: " + goalId));

        return savingsGoalMapper.toResponse(goal);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SavingsGoalResponse> getGoals(UUID userId, GoalStatus status) {
        List<SavingsGoal> goals;
        if (status != null) {
            goals = savingsGoalRepository.findAllByUserIdAndStatusOrderByTargetDateAsc(userId, status);
        } else {
            goals = savingsGoalRepository.findAllByUserIdOrderByTargetDateAsc(userId);
        }

        return goals.stream()
                .map(savingsGoalMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public void deleteGoal(UUID userId, UUID goalId) {
        log.info("Deleting savings goal {} for user {}", goalId, userId);

        SavingsGoal goal = savingsGoalRepository.findByIdAndUserId(goalId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Savings goal not found with id: " + goalId));

        savingsGoalRepository.delete(goal);
    }

    @Override
    public GoalContributionResponse addContribution(UUID userId, UUID goalId, GoalContributionRequest request) {
        log.info("Adding contribution of {} to goal {} for user {}", request.getAmount(), goalId, userId);

        SavingsGoal goal = savingsGoalRepository.findByIdAndUserId(goalId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Savings goal not found with id: " + goalId));

        if (goal.getStatus() == GoalStatus.CANCELLED) {
            throw new BadRequestException("Cannot contribute to a cancelled savings goal");
        }

        BigDecimal amount = request.getAmount().setScale(4, RoundingMode.HALF_UP);
        Transaction linkedTransaction = null;

        // If source account specified, debit account balance & record transaction
        if (request.getAccountId() != null) {
            Account account = accountRepository.findByIdAndUserId(request.getAccountId(), userId)
                    .orElseThrow(() -> new ResourceNotFoundException("Account not found with id: " + request.getAccountId()));

            if (account.getCurrentBalance().compareTo(amount) < 0) {
                throw new BadRequestException("Insufficient balance in account '" + account.getName() + "'");
            }

            account.setCurrentBalance(account.getCurrentBalance().subtract(amount));
            accountRepository.save(account);

            linkedTransaction = Transaction.builder()
                    .user(goal.getUser())
                    .account(account)
                    .amount(amount)
                    .type(TransactionType.EXPENSE)
                    .description("Contribution to goal: " + goal.getName())
                    .transactionDate(Instant.now())
                    .paymentMethod(PaymentMethod.OTHER)
                    .notes(request.getNotes())
                    .build();
            linkedTransaction = transactionRepository.save(linkedTransaction);
        }

        GoalContribution contribution = GoalContribution.builder()
                .goal(goal)
                .user(goal.getUser())
                .transaction(linkedTransaction)
                .amount(amount)
                .contributionDate(Instant.now())
                .notes(request.getNotes())
                .build();

        GoalContribution savedContribution = goalContributionRepository.save(contribution);

        // Update goal current amount
        BigDecimal newCurrentAmount = goal.getCurrentAmount().add(amount);
        goal.setCurrentAmount(newCurrentAmount);

        // Check if goal reached
        if (newCurrentAmount.compareTo(goal.getTargetAmount()) >= 0 && goal.getStatus() != GoalStatus.COMPLETED) {
            goal.setStatus(GoalStatus.COMPLETED);

            Notification notification = Notification.builder()
                    .user(goal.getUser())
                    .title("Goal Achieved!")
                    .message(String.format("Congratulations! You've achieved your savings goal '%s' of %s!",
                            goal.getName(), goal.getTargetAmount().setScale(2, RoundingMode.HALF_UP)))
                    .type(NotificationType.GOAL_REACHED)
                    .referenceId(goal.getId())
                    .isRead(false)
                    .build();
            notificationRepository.save(notification);
        }

        savingsGoalRepository.save(goal);

        return savingsGoalMapper.toContributionResponse(savedContribution);
    }

    @Override
    @Transactional(readOnly = true)
    public List<GoalContributionResponse> getGoalContributions(UUID userId, UUID goalId) {
        // Verify goal belongs to user
        if (!savingsGoalRepository.existsById(goalId)) {
            throw new ResourceNotFoundException("Savings goal not found with id: " + goalId);
        }

        List<GoalContribution> contributions = goalContributionRepository.findAllByGoalIdAndUserIdOrderByContributionDateDesc(goalId, userId);
        return contributions.stream()
                .map(savingsGoalMapper::toContributionResponse)
                .collect(Collectors.toList());
    }
}
