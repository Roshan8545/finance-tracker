package com.fintrack.service.impl;

import com.fintrack.dto.request.BudgetRequest;
import com.fintrack.dto.response.BudgetResponse;
import com.fintrack.entity.Budget;
import com.fintrack.entity.Category;
import com.fintrack.entity.Notification;
import com.fintrack.entity.User;
import com.fintrack.entity.enums.NotificationType;
import com.fintrack.exception.DuplicateResourceException;
import com.fintrack.exception.ResourceNotFoundException;
import com.fintrack.mapper.BudgetMapper;
import com.fintrack.repository.BudgetRepository;
import com.fintrack.repository.CategoryRepository;
import com.fintrack.repository.NotificationRepository;
import com.fintrack.repository.TransactionRepository;
import com.fintrack.repository.UserRepository;
import com.fintrack.service.BudgetService;
import com.fintrack.service.EmailNotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class BudgetServiceImpl implements BudgetService {

    private static final Logger log = LoggerFactory.getLogger(BudgetServiceImpl.class);

    private final BudgetRepository budgetRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;
    private final NotificationRepository notificationRepository;
    private final BudgetMapper budgetMapper;
    private EmailNotificationService emailNotificationService;

    @Autowired(required = false)
    public void setEmailNotificationService(EmailNotificationService emailNotificationService) {
        this.emailNotificationService = emailNotificationService;
    }

    public BudgetServiceImpl(BudgetRepository budgetRepository,
                             CategoryRepository categoryRepository,
                             UserRepository userRepository,
                             TransactionRepository transactionRepository,
                             NotificationRepository notificationRepository,
                             BudgetMapper budgetMapper) {
        this.budgetRepository = budgetRepository;
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
        this.transactionRepository = transactionRepository;
        this.notificationRepository = notificationRepository;
        this.budgetMapper = budgetMapper;
    }

    @Override
    public BudgetResponse createBudget(UUID userId, BudgetRequest request) {
        log.info("Creating budget for user {} category {} ({}/{})", userId, request.getCategoryId(), request.getPeriodMonth(), request.getPeriodYear());

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + request.getCategoryId()));

        // Ensure category is either system default or belongs to user
        if (category.getUser() != null && !category.getUser().getId().equals(userId)) {
            throw new ResourceNotFoundException("Category not found with id: " + request.getCategoryId());
        }

        if (budgetRepository.existsByUserIdAndCategoryIdAndPeriodMonthAndPeriodYear(
                userId, request.getCategoryId(), request.getPeriodMonth(), request.getPeriodYear())) {
            throw new DuplicateResourceException(
                    String.format("Budget already exists for category '%s' in period %d/%d",
                            category.getName(), request.getPeriodMonth(), request.getPeriodYear()));
        }

        int threshold = request.getAlertThresholdPercentage() != null ? request.getAlertThresholdPercentage() : 80;

        Budget budget = Budget.builder()
                .user(user)
                .category(category)
                .amount(request.getAmount().setScale(4, RoundingMode.HALF_UP))
                .periodMonth(request.getPeriodMonth())
                .periodYear(request.getPeriodYear())
                .alertThresholdPercentage(threshold)
                .isActive(true)
                .build();

        Budget savedBudget = budgetRepository.save(budget);

        BigDecimal spentAmount = calculateSpentAmount(userId, request.getCategoryId(), request.getPeriodMonth(), request.getPeriodYear());
        checkAndCreateAlerts(user, savedBudget, spentAmount);

        return budgetMapper.toResponse(savedBudget, spentAmount);
    }

    @Override
    public BudgetResponse updateBudget(UUID userId, UUID budgetId, BudgetRequest request) {
        log.info("Updating budget {} for user {}", budgetId, userId);

        Budget budget = budgetRepository.findByIdAndUserId(budgetId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Budget not found with id: " + budgetId));

        if (request.getCategoryId() != null && !request.getCategoryId().equals(budget.getCategory().getId())) {
            Category newCategory = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + request.getCategoryId()));
            if (newCategory.getUser() != null && !newCategory.getUser().getId().equals(userId)) {
                throw new ResourceNotFoundException("Category not found with id: " + request.getCategoryId());
            }

            if (budgetRepository.existsByUserIdAndCategoryIdAndPeriodMonthAndPeriodYear(
                    userId, request.getCategoryId(), request.getPeriodMonth(), request.getPeriodYear())) {
                throw new DuplicateResourceException(
                        String.format("Budget already exists for category '%s' in period %d/%d",
                                newCategory.getName(), request.getPeriodMonth(), request.getPeriodYear()));
            }
            budget.setCategory(newCategory);
        }

        budget.setAmount(request.getAmount().setScale(4, RoundingMode.HALF_UP));
        budget.setPeriodMonth(request.getPeriodMonth());
        budget.setPeriodYear(request.getPeriodYear());
        if (request.getAlertThresholdPercentage() != null) {
            budget.setAlertThresholdPercentage(request.getAlertThresholdPercentage());
        }

        Budget updatedBudget = budgetRepository.save(budget);

        BigDecimal spentAmount = calculateSpentAmount(userId, updatedBudget.getCategory().getId(), updatedBudget.getPeriodMonth(), updatedBudget.getPeriodYear());
        checkAndCreateAlerts(updatedBudget.getUser(), updatedBudget, spentAmount);

        return budgetMapper.toResponse(updatedBudget, spentAmount);
    }

    @Override
    @Transactional(readOnly = true)
    public BudgetResponse getBudgetById(UUID userId, UUID budgetId) {
        Budget budget = budgetRepository.findByIdAndUserId(budgetId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Budget not found with id: " + budgetId));

        BigDecimal spentAmount = calculateSpentAmount(userId, budget.getCategory().getId(), budget.getPeriodMonth(), budget.getPeriodYear());
        return budgetMapper.toResponse(budget, spentAmount);
    }

    @Override
    @Transactional(readOnly = true)
    public List<BudgetResponse> getBudgets(UUID userId, Integer month, Integer year) {
        int targetMonth = month != null ? month : LocalDate.now().getMonthValue();
        int targetYear = year != null ? year : LocalDate.now().getYear();

        List<Budget> budgets = budgetRepository.findAllByUserIdAndPeriodMonthAndPeriodYear(userId, targetMonth, targetYear);

        return budgets.stream()
                .map(b -> {
                    BigDecimal spent = calculateSpentAmount(userId, b.getCategory().getId(), targetMonth, targetYear);
                    return budgetMapper.toResponse(b, spent);
                })
                .collect(Collectors.toList());
    }

    @Override
    public void deleteBudget(UUID userId, UUID budgetId) {
        log.info("Deleting budget {} for user {}", budgetId, userId);

        Budget budget = budgetRepository.findByIdAndUserId(budgetId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Budget not found with id: " + budgetId));

        budgetRepository.delete(budget);
    }

    private BigDecimal calculateSpentAmount(UUID userId, UUID categoryId, int month, int year) {
        YearMonth ym = YearMonth.of(year, month);
        Instant start = ym.atDay(1).atStartOfDay(ZoneOffset.UTC).toInstant();
        Instant end = ym.atEndOfMonth().atTime(LocalTime.MAX).atZone(ZoneOffset.UTC).toInstant();

        BigDecimal spent = transactionRepository.sumExpensesByCategoryAndDateRange(userId, categoryId, start, end);
        return spent != null ? spent : BigDecimal.ZERO;
    }

    private void checkAndCreateAlerts(User user, Budget budget, BigDecimal spentAmount) {
        if (budget.getAmount() == null || budget.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }

        BigDecimal percentageUsed = spentAmount.divide(budget.getAmount(), 4, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100));

        if (spentAmount.compareTo(budget.getAmount()) > 0) {
            Notification notification = Notification.builder()
                    .user(user)
                    .title("Budget Exceeded")
                    .message(String.format("You have exceeded your budget of %s for category '%s'. Current spent: %s",
                            budget.getAmount().setScale(2, RoundingMode.HALF_UP),
                            budget.getCategory().getName(),
                            spentAmount.setScale(2, RoundingMode.HALF_UP)))
                    .type(NotificationType.BUDGET_EXCEEDED)
                    .referenceId(budget.getId())
                    .isRead(false)
                    .build();
            notificationRepository.save(notification);
            if (emailNotificationService != null && user.getEmail() != null) {
                emailNotificationService.sendEmail(user.getEmail(), "FinTrack: " + notification.getTitle(), "<p>" + notification.getMessage() + "</p>");
            }
        } else if (percentageUsed.compareTo(BigDecimal.valueOf(budget.getAlertThresholdPercentage())) >= 0) {
            Notification notification = Notification.builder()
                    .user(user)
                    .title("Budget Alert Threshold Reached")
                    .message(String.format("You have reached %s%% of your budget for category '%s'. Spent: %s of %s",
                            percentageUsed.setScale(1, RoundingMode.HALF_UP),
                            budget.getCategory().getName(),
                            spentAmount.setScale(2, RoundingMode.HALF_UP),
                            budget.getAmount().setScale(2, RoundingMode.HALF_UP)))
                    .type(NotificationType.BUDGET_WARNING)
                    .referenceId(budget.getId())
                    .isRead(false)
                    .build();
            notificationRepository.save(notification);
        }
    }
}
