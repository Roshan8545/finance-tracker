package com.fintrack.service;

import com.fintrack.dto.request.TransactionRequest;
import com.fintrack.dto.response.TransactionResponse;
import com.fintrack.entity.Account;
import com.fintrack.entity.Category;
import com.fintrack.entity.Transaction;
import com.fintrack.entity.User;
import com.fintrack.entity.enums.AccountType;
import com.fintrack.entity.enums.CategoryType;
import com.fintrack.entity.enums.TransactionType;
import com.fintrack.exception.ResourceNotFoundException;
import com.fintrack.mapper.TransactionMapper;
import com.fintrack.repository.AccountRepository;
import com.fintrack.repository.CategoryRepository;
import com.fintrack.repository.TransactionRepository;
import com.fintrack.repository.UserRepository;
import com.fintrack.service.impl.TransactionServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("TransactionService Ledger & Double-Entry Math Tests")
class TransactionServiceTest {

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private AuditLogService auditLogService;

    private final TransactionMapper transactionMapper = new TransactionMapper();

    private TransactionServiceImpl transactionService;

    private User owner;
    private UUID ownerId;
    private Account checkingAccount;
    private Account savingsAccount;
    private Category salaryCategory;

    @BeforeEach
    void setUp() {
        ownerId = UUID.randomUUID();
        owner = User.builder().email("owner@fintrack.local").fullName("Owner").build();
        owner.setId(ownerId);

        checkingAccount = Account.builder()
                .user(owner)
                .name("Checking")
                .accountType(AccountType.BANK)
                .currentBalance(new BigDecimal("1000.0000"))
                .currency("USD")
                .build();
        checkingAccount.setId(UUID.randomUUID());

        savingsAccount = Account.builder()
                .user(owner)
                .name("Savings")
                .accountType(AccountType.SAVINGS)
                .currentBalance(new BigDecimal("2000.0000"))
                .currency("USD")
                .build();
        savingsAccount.setId(UUID.randomUUID());

        salaryCategory = Category.builder()
                .user(owner)
                .name("Salary")
                .type(CategoryType.INCOME)
                .build();
        salaryCategory.setId(UUID.randomUUID());

        transactionService = new TransactionServiceImpl(
                transactionRepository,
                accountRepository,
                categoryRepository,
                userRepository,
                transactionMapper,
                auditLogService
        );
    }

    @Test
    @DisplayName("INCOME: Should add amount to account balance")
    void testIncomeTransactionAddsBalance() {
        TransactionRequest request = TransactionRequest.builder()
                .accountId(checkingAccount.getId())
                .categoryId(salaryCategory.getId())
                .amount(new BigDecimal("500.00"))
                .type(TransactionType.INCOME)
                .description("Monthly bonus")
                .build();

        when(userRepository.findById(ownerId)).thenReturn(Optional.of(owner));
        when(accountRepository.findByIdAndUserId(checkingAccount.getId(), ownerId)).thenReturn(Optional.of(checkingAccount));
        when(categoryRepository.findById(salaryCategory.getId())).thenReturn(Optional.of(salaryCategory));
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(i -> {
            Transaction tx = i.getArgument(0);
            tx.setId(UUID.randomUUID());
            return tx;
        });

        TransactionResponse response = transactionService.createTransaction(ownerId, request);

        assertNotNull(response);
        assertEquals(new BigDecimal("1500.0000"), checkingAccount.getCurrentBalance());
        verify(accountRepository).save(checkingAccount);
    }

    @Test
    @DisplayName("EXPENSE: Should subtract amount from account balance")
    void testExpenseTransactionSubtractsBalance() {
        TransactionRequest request = TransactionRequest.builder()
                .accountId(checkingAccount.getId())
                .amount(new BigDecimal("200.00"))
                .type(TransactionType.EXPENSE)
                .description("Grocery shopping")
                .build();

        when(userRepository.findById(ownerId)).thenReturn(Optional.of(owner));
        when(accountRepository.findByIdAndUserId(checkingAccount.getId(), ownerId)).thenReturn(Optional.of(checkingAccount));
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(i -> {
            Transaction tx = i.getArgument(0);
            tx.setId(UUID.randomUUID());
            return tx;
        });

        TransactionResponse response = transactionService.createTransaction(ownerId, request);

        assertNotNull(response);
        assertEquals(new BigDecimal("800.0000"), checkingAccount.getCurrentBalance());
        verify(accountRepository).save(checkingAccount);
    }

    @Test
    @DisplayName("TRANSFER: Should debit source and credit target account atomically")
    void testTransferTransactionDebitAndCredit() {
        TransactionRequest request = TransactionRequest.builder()
                .accountId(checkingAccount.getId())
                .targetAccountId(savingsAccount.getId())
                .amount(new BigDecimal("300.00"))
                .type(TransactionType.TRANSFER)
                .description("Transfer to emergency savings")
                .build();

        when(userRepository.findById(ownerId)).thenReturn(Optional.of(owner));
        when(accountRepository.findByIdAndUserId(checkingAccount.getId(), ownerId)).thenReturn(Optional.of(checkingAccount));
        when(accountRepository.findByIdAndUserId(savingsAccount.getId(), ownerId)).thenReturn(Optional.of(savingsAccount));
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(i -> {
            Transaction tx = i.getArgument(0);
            tx.setId(UUID.randomUUID());
            return tx;
        });

        TransactionResponse response = transactionService.createTransaction(ownerId, request);

        assertNotNull(response);
        assertEquals(new BigDecimal("700.0000"), checkingAccount.getCurrentBalance());
        assertEquals(new BigDecimal("2300.0000"), savingsAccount.getCurrentBalance());
        verify(accountRepository).save(checkingAccount);
        verify(accountRepository).save(savingsAccount);
    }

    @Test
    @DisplayName("DELETE: Should reverse balance impact on account before deleting")
    void testDeleteTransactionReversesBalance() {
        UUID txId = UUID.randomUUID();
        Transaction existingExpense = Transaction.builder()
                .user(owner)
                .account(checkingAccount)
                .amount(new BigDecimal("150.0000"))
                .type(TransactionType.EXPENSE)
                .description("Lunch")
                .transactionDate(Instant.now())
                .build();
        existingExpense.setId(txId);

        when(transactionRepository.findByIdAndUserId(txId, ownerId)).thenReturn(Optional.of(existingExpense));

        transactionService.deleteTransaction(txId, ownerId);

        // Deleting an expense of 150 restores balance from 1000 to 1150
        assertEquals(new BigDecimal("1150.0000"), checkingAccount.getCurrentBalance());
        verify(transactionRepository).delete(existingExpense);
    }

    @Test
    @DisplayName("DEFENSE-IN-DEPTH: Another user cannot operate on owner's accounts")
    void testCrossTenantAccountAccessDenied() {
        UUID attackerId = UUID.randomUUID();
        TransactionRequest request = TransactionRequest.builder()
                .accountId(checkingAccount.getId())
                .amount(new BigDecimal("100.00"))
                .type(TransactionType.EXPENSE)
                .description("Exploit attempt")
                .build();

        when(userRepository.findById(attackerId)).thenReturn(Optional.of(User.builder().email("att@fintrack.local").build()));
        when(accountRepository.findByIdAndUserId(checkingAccount.getId(), attackerId)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            transactionService.createTransaction(attackerId, request);
        });

        // Account balance remains untouched
        assertEquals(new BigDecimal("1000.0000"), checkingAccount.getCurrentBalance());
    }
}
