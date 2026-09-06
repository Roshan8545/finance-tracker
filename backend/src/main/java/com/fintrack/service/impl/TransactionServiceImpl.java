package com.fintrack.service.impl;

import com.fintrack.dto.request.TransactionRequest;
import com.fintrack.dto.response.TransactionResponse;
import com.fintrack.entity.Account;
import com.fintrack.entity.Category;
import com.fintrack.entity.Transaction;
import com.fintrack.entity.User;
import com.fintrack.entity.enums.AuditAction;
import com.fintrack.entity.enums.TransactionType;
import com.fintrack.exception.FinTrackException;
import com.fintrack.exception.ResourceNotFoundException;
import com.fintrack.mapper.TransactionMapper;
import com.fintrack.repository.AccountRepository;
import com.fintrack.repository.CategoryRepository;
import com.fintrack.repository.TransactionRepository;
import com.fintrack.repository.UserRepository;
import com.fintrack.service.AuditLogService;
import com.fintrack.service.TransactionService;
import com.fintrack.specification.TransactionSpecification;
import com.fintrack.util.MoneyUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Service
public class TransactionServiceImpl implements TransactionService {

    private final TransactionRepository transactionRepository;
    private final AccountRepository accountRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;
    private final TransactionMapper transactionMapper;
    private final AuditLogService auditLogService;

    public TransactionServiceImpl(
            TransactionRepository transactionRepository,
            AccountRepository accountRepository,
            CategoryRepository categoryRepository,
            UserRepository userRepository,
            TransactionMapper transactionMapper,
            AuditLogService auditLogService) {
        this.transactionRepository = transactionRepository;
        this.accountRepository = accountRepository;
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
        this.transactionMapper = transactionMapper;
        this.auditLogService = auditLogService;
    }

    @Override
    @Transactional
    public TransactionResponse createTransaction(UUID userId, TransactionRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        Account sourceAccount = accountRepository.findByIdAndUserId(request.getAccountId(), userId)
                .orElseThrow(() -> new ResourceNotFoundException("Account", "id", request.getAccountId()));

        Account targetAccount = null;
        if (request.getType() == TransactionType.TRANSFER) {
            if (request.getTargetAccountId() == null) {
                throw new FinTrackException("Target account is required for transfer transactions");
            }
            if (request.getTargetAccountId().equals(request.getAccountId())) {
                throw new FinTrackException("Source and target accounts must be different");
            }
            targetAccount = accountRepository.findByIdAndUserId(request.getTargetAccountId(), userId)
                    .orElseThrow(() -> new ResourceNotFoundException("Target Account", "id", request.getTargetAccountId()));
        }

        Category category = null;
        if (request.getCategoryId() != null) {
            category = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Category", "id", request.getCategoryId()));
            if (!category.isSystemDefault() && (category.getUser() == null || !category.getUser().getId().equals(userId))) {
                throw new ResourceNotFoundException("Category", "id", request.getCategoryId());
            }
        }

        BigDecimal storageAmount = MoneyUtils.roundForStorage(request.getAmount());

        // Apply ledger balance impact
        applyBalanceImpact(sourceAccount, targetAccount, request.getType(), storageAmount);
        accountRepository.save(sourceAccount);
        if (targetAccount != null) {
            accountRepository.save(targetAccount);
        }

        Transaction transaction = Transaction.builder()
                .user(user)
                .account(sourceAccount)
                .category(category)
                .targetAccount(targetAccount)
                .amount(storageAmount)
                .type(request.getType())
                .description(request.getDescription().trim())
                .transactionDate(request.getTransactionDate() != null ? request.getTransactionDate() : Instant.now())
                .paymentMethod(request.getPaymentMethod())
                .notes(request.getNotes())
                .build();

        Transaction saved = transactionRepository.save(transaction);
        auditLogService.log(user, AuditAction.CREATE_TRANSACTION, "TRANSACTION", saved.getId().toString(),
                "Created " + saved.getType() + " transaction of " + saved.getAmount(), null, null, "SUCCESS");

        return transactionMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public TransactionResponse getTransactionById(UUID transactionId, UUID userId) {
        Transaction tx = transactionRepository.findByIdAndUserId(transactionId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction", "id", transactionId));
        return transactionMapper.toResponse(tx);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TransactionResponse> getTransactions(
            UUID userId,
            TransactionType type,
            UUID categoryId,
            UUID accountId,
            Instant fromDate,
            Instant toDate,
            BigDecimal minAmount,
            BigDecimal maxAmount,
            String search,
            Pageable pageable) {

        Specification<Transaction> spec = TransactionSpecification.withFilters(
                userId, type, categoryId, accountId, fromDate, toDate, minAmount, maxAmount, search
        );

        return transactionRepository.findAll(spec, pageable)
                .map(transactionMapper::toResponse);
    }

    @Override
    @Transactional
    public TransactionResponse updateTransaction(UUID transactionId, UUID userId, TransactionRequest request) {
        Transaction tx = transactionRepository.findByIdAndUserId(transactionId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction", "id", transactionId));

        // Step 1: Reverse previous transaction impact on ledger
        reverseBalanceImpact(tx.getAccount(), tx.getTargetAccount(), tx.getType(), tx.getAmount());
        accountRepository.save(tx.getAccount());
        if (tx.getTargetAccount() != null) {
            accountRepository.save(tx.getTargetAccount());
        }

        // Step 2: Determine new accounts and category
        Account newSource = accountRepository.findByIdAndUserId(request.getAccountId(), userId)
                .orElseThrow(() -> new ResourceNotFoundException("Account", "id", request.getAccountId()));

        Account newTarget = null;
        if (request.getType() == TransactionType.TRANSFER) {
            if (request.getTargetAccountId() == null) {
                throw new FinTrackException("Target account is required for transfer transactions");
            }
            if (request.getTargetAccountId().equals(request.getAccountId())) {
                throw new FinTrackException("Source and target accounts must be different");
            }
            newTarget = accountRepository.findByIdAndUserId(request.getTargetAccountId(), userId)
                    .orElseThrow(() -> new ResourceNotFoundException("Target Account", "id", request.getTargetAccountId()));
        }

        Category newCategory = null;
        if (request.getCategoryId() != null) {
            newCategory = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Category", "id", request.getCategoryId()));
            if (!newCategory.isSystemDefault() && (newCategory.getUser() == null || !newCategory.getUser().getId().equals(userId))) {
                throw new ResourceNotFoundException("Category", "id", request.getCategoryId());
            }
        }

        BigDecimal newStorageAmount = MoneyUtils.roundForStorage(request.getAmount());

        // Step 3: Apply new transaction impact
        applyBalanceImpact(newSource, newTarget, request.getType(), newStorageAmount);
        accountRepository.save(newSource);
        if (newTarget != null) {
            accountRepository.save(newTarget);
        }

        // Step 4: Update transaction entity
        tx.setAccount(newSource);
        tx.setTargetAccount(newTarget);
        tx.setCategory(newCategory);
        tx.setAmount(newStorageAmount);
        tx.setType(request.getType());
        tx.setDescription(request.getDescription().trim());
        tx.setTransactionDate(request.getTransactionDate() != null ? request.getTransactionDate() : tx.getTransactionDate());
        tx.setPaymentMethod(request.getPaymentMethod());
        tx.setNotes(request.getNotes());

        Transaction updated = transactionRepository.save(tx);
        auditLogService.log(tx.getUser(), AuditAction.UPDATE_TRANSACTION, "TRANSACTION", transactionId.toString(),
                "Updated transaction", null, null, "SUCCESS");

        return transactionMapper.toResponse(updated);
    }

    @Override
    @Transactional
    public void deleteTransaction(UUID transactionId, UUID userId) {
        Transaction tx = transactionRepository.findByIdAndUserId(transactionId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction", "id", transactionId));

        // Reverse balance impact before deleting
        reverseBalanceImpact(tx.getAccount(), tx.getTargetAccount(), tx.getType(), tx.getAmount());
        accountRepository.save(tx.getAccount());
        if (tx.getTargetAccount() != null) {
            accountRepository.save(tx.getTargetAccount());
        }

        transactionRepository.delete(tx);
        auditLogService.log(tx.getUser(), AuditAction.DELETE_TRANSACTION, "TRANSACTION", transactionId.toString(),
                "Deleted transaction", null, null, "SUCCESS");
    }

    private void applyBalanceImpact(Account source, Account target, TransactionType type, BigDecimal amount) {
        switch (type) {
            case INCOME -> source.setCurrentBalance(source.getCurrentBalance().add(amount));
            case EXPENSE -> source.setCurrentBalance(source.getCurrentBalance().subtract(amount));
            case TRANSFER -> {
                source.setCurrentBalance(source.getCurrentBalance().subtract(amount));
                if (target != null) {
                    target.setCurrentBalance(target.getCurrentBalance().add(amount));
                }
            }
        }
    }

    private void reverseBalanceImpact(Account source, Account target, TransactionType type, BigDecimal amount) {
        switch (type) {
            case INCOME -> source.setCurrentBalance(source.getCurrentBalance().subtract(amount));
            case EXPENSE -> source.setCurrentBalance(source.getCurrentBalance().add(amount));
            case TRANSFER -> {
                source.setCurrentBalance(source.getCurrentBalance().add(amount));
                if (target != null) {
                    target.setCurrentBalance(target.getCurrentBalance().subtract(amount));
                }
            }
        }
    }
}
