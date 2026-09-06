package com.fintrack.service.impl;

import com.fintrack.dto.request.RecurringTransactionRequest;
import com.fintrack.dto.response.RecurringTransactionResponse;
import com.fintrack.entity.*;
import com.fintrack.entity.enums.NotificationType;
import com.fintrack.entity.enums.PaymentMethod;
import com.fintrack.entity.enums.TransactionType;
import com.fintrack.exception.BadRequestException;
import com.fintrack.exception.ResourceNotFoundException;
import com.fintrack.mapper.RecurringTransactionMapper;
import com.fintrack.repository.*;
import com.fintrack.service.RecurringTransactionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class RecurringTransactionServiceImpl implements RecurringTransactionService {

    private static final Logger log = LoggerFactory.getLogger(RecurringTransactionServiceImpl.class);

    private final RecurringTransactionRepository recurringTransactionRepository;
    private final AccountRepository accountRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;
    private final NotificationRepository notificationRepository;
    private final RecurringTransactionMapper recurringTransactionMapper;

    public RecurringTransactionServiceImpl(RecurringTransactionRepository recurringTransactionRepository,
                                           AccountRepository accountRepository,
                                           CategoryRepository categoryRepository,
                                           UserRepository userRepository,
                                           TransactionRepository transactionRepository,
                                           NotificationRepository notificationRepository,
                                           RecurringTransactionMapper recurringTransactionMapper) {
        this.recurringTransactionRepository = recurringTransactionRepository;
        this.accountRepository = accountRepository;
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
        this.transactionRepository = transactionRepository;
        this.notificationRepository = notificationRepository;
        this.recurringTransactionMapper = recurringTransactionMapper;
    }

    @Override
    public RecurringTransactionResponse createRecurringTransaction(UUID userId, RecurringTransactionRequest request) {
        log.info("Creating recurring transaction '{}' for user {}", request.getDescription(), userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        Account account = accountRepository.findByIdAndUserId(request.getAccountId(), userId)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found with id: " + request.getAccountId()));

        Category category = null;
        if (request.getCategoryId() != null) {
            category = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + request.getCategoryId()));
            if (category.getUser() != null && !category.getUser().getId().equals(userId)) {
                throw new ResourceNotFoundException("Category not found with id: " + request.getCategoryId());
            }
        }

        if (request.getEndDate() != null && request.getEndDate().isBefore(request.getStartDate())) {
            throw new BadRequestException("End date cannot be before start date");
        }

        RecurringTransaction rt = RecurringTransaction.builder()
                .user(user)
                .account(account)
                .category(category)
                .amount(request.getAmount().setScale(4, RoundingMode.HALF_UP))
                .type(request.getType())
                .description(request.getDescription().trim())
                .frequency(request.getFrequency())
                .startDate(request.getStartDate())
                .nextRunDate(request.getStartDate())
                .endDate(request.getEndDate())
                .isActive(true)
                .build();

        RecurringTransaction saved = recurringTransactionRepository.save(rt);
        return recurringTransactionMapper.toResponse(saved);
    }

    @Override
    public RecurringTransactionResponse updateRecurringTransaction(UUID userId, UUID id, RecurringTransactionRequest request) {
        log.info("Updating recurring transaction {} for user {}", id, userId);

        RecurringTransaction rt = recurringTransactionRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Recurring transaction not found with id: " + id));

        Account account = accountRepository.findByIdAndUserId(request.getAccountId(), userId)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found with id: " + request.getAccountId()));

        Category category = null;
        if (request.getCategoryId() != null) {
            category = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + request.getCategoryId()));
            if (category.getUser() != null && !category.getUser().getId().equals(userId)) {
                throw new ResourceNotFoundException("Category not found with id: " + request.getCategoryId());
            }
        }

        if (request.getEndDate() != null && request.getEndDate().isBefore(request.getStartDate())) {
            throw new BadRequestException("End date cannot be before start date");
        }

        rt.setAccount(account);
        rt.setCategory(category);
        rt.setAmount(request.getAmount().setScale(4, RoundingMode.HALF_UP));
        rt.setType(request.getType());
        rt.setDescription(request.getDescription().trim());
        rt.setFrequency(request.getFrequency());
        rt.setStartDate(request.getStartDate());
        rt.setEndDate(request.getEndDate());

        if (rt.getNextRunDate().isBefore(request.getStartDate())) {
            rt.setNextRunDate(request.getStartDate());
        }

        RecurringTransaction updated = recurringTransactionRepository.save(rt);
        return recurringTransactionMapper.toResponse(updated);
    }

    @Override
    @Transactional(readOnly = true)
    public RecurringTransactionResponse getRecurringTransactionById(UUID userId, UUID id) {
        RecurringTransaction rt = recurringTransactionRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Recurring transaction not found with id: " + id));
        return recurringTransactionMapper.toResponse(rt);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RecurringTransactionResponse> getRecurringTransactions(UUID userId) {
        return recurringTransactionRepository.findAllByUserIdOrderByStartDateDesc(userId)
                .stream()
                .map(recurringTransactionMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public void deleteRecurringTransaction(UUID userId, UUID id) {
        log.info("Deleting recurring transaction {} for user {}", id, userId);

        RecurringTransaction rt = recurringTransactionRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Recurring transaction not found with id: " + id));

        recurringTransactionRepository.delete(rt);
    }

    @Override
    public RecurringTransactionResponse toggleActiveStatus(UUID userId, UUID id, boolean active) {
        RecurringTransaction rt = recurringTransactionRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Recurring transaction not found with id: " + id));

        rt.setActive(active);
        RecurringTransaction updated = recurringTransactionRepository.save(rt);
        return recurringTransactionMapper.toResponse(updated);
    }

    @Override
    public int processDueRecurringTransactions() {
        LocalDate today = LocalDate.now();
        List<RecurringTransaction> dueTransactions =
                recurringTransactionRepository.findAllByNextRunDateLessThanEqualAndIsActiveTrue(today);

        log.info("Found {} due recurring transactions to process as of {}", dueTransactions.size(), today);

        int processedCount = 0;
        for (RecurringTransaction rt : dueTransactions) {
            try {
                processSingleRecurringTransaction(rt);
                processedCount++;
            } catch (Exception e) {
                log.error("Failed to process recurring transaction with id {}: {}", rt.getId(), e.getMessage(), e);
            }
        }

        return processedCount;
    }

    private void processSingleRecurringTransaction(RecurringTransaction rt) {
        Account account = rt.getAccount();
        if (rt.getType() == TransactionType.INCOME) {
            account.setCurrentBalance(account.getCurrentBalance().add(rt.getAmount()));
        } else if (rt.getType() == TransactionType.EXPENSE) {
            account.setCurrentBalance(account.getCurrentBalance().subtract(rt.getAmount()));
        }
        accountRepository.save(account);

        Transaction transaction = Transaction.builder()
                .user(rt.getUser())
                .account(account)
                .category(rt.getCategory())
                .amount(rt.getAmount())
                .type(rt.getType())
                .description("[Recurring] " + rt.getDescription())
                .transactionDate(Instant.now())
                .paymentMethod(PaymentMethod.OTHER)
                .notes("Automated execution for recurring schedule " + rt.getId())
                .build();
        transactionRepository.save(transaction);

        // Advance nextRunDate
        LocalDate nextDate = rt.getNextRunDate();
        switch (rt.getFrequency()) {
            case DAILY -> nextDate = nextDate.plusDays(1);
            case WEEKLY -> nextDate = nextDate.plusWeeks(1);
            case MONTHLY -> nextDate = nextDate.plusMonths(1);
            case YEARLY -> nextDate = nextDate.plusYears(1);
        }

        if (rt.getEndDate() != null && nextDate.isAfter(rt.getEndDate())) {
            rt.setActive(false);
            log.info("Recurring transaction {} reached end date {}. Marking inactive.", rt.getId(), rt.getEndDate());
        }

        rt.setNextRunDate(nextDate);
        rt.setLastProcessedAt(Instant.now());
        recurringTransactionRepository.save(rt);

        Notification notification = Notification.builder()
                .user(rt.getUser())
                .title("Recurring Transaction Processed")
                .message(String.format("Recurring %s of %s for '%s' has been processed.",
                        rt.getType().name().toLowerCase(),
                        rt.getAmount().setScale(2, RoundingMode.HALF_UP),
                        rt.getDescription()))
                .type(NotificationType.RECURRING_DUE)
                .referenceId(rt.getId())
                .isRead(false)
                .build();
        notificationRepository.save(notification);

        log.info("Successfully executed recurring transaction {} for user {}, next run: {}",
                rt.getId(), rt.getUser().getId(), nextDate);
    }
}
