package com.fintrack.service;

import com.fintrack.entity.*;
import com.fintrack.entity.enums.AccountType;
import com.fintrack.entity.enums.CategoryType;
import com.fintrack.entity.enums.PaymentMethod;
import com.fintrack.entity.enums.TransactionType;
import com.fintrack.repository.AccountRepository;
import com.fintrack.repository.BudgetRepository;
import com.fintrack.repository.TransactionRepository;
import com.fintrack.repository.UserRepository;
import com.fintrack.service.impl.ReportServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("ReportService CSV & PDF Generation Tests")
class ReportServiceTest {

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private BudgetRepository budgetRepository;

    private ReportServiceImpl reportService;

    private User user;
    private UUID userId;
    private Account account;
    private UUID accountId;
    private Category category;
    private Transaction transaction;

    @BeforeEach
    void setUp() {
        reportService = new ReportServiceImpl(
                transactionRepository,
                accountRepository,
                userRepository,
                budgetRepository
        );

        userId = UUID.randomUUID();
        user = User.builder()
                .email("statement@fintrack.com")
                .fullName("Jane Financial")
                .build();
        user.setId(userId);

        accountId = UUID.randomUUID();
        account = Account.builder()
                .user(user)
                .name("Checking Account")
                .accountType(AccountType.BANK)
                .currency("USD")
                .currentBalance(BigDecimal.valueOf(2500.00))
                .build();
        account.setId(accountId);

        category = Category.builder()
                .name("Groceries")
                .type(CategoryType.EXPENSE)
                .colorHex("#22C55E")
                .icon("shopping-cart")
                .build();
        category.setId(UUID.randomUUID());

        transaction = Transaction.builder()
                .user(user)
                .account(account)
                .category(category)
                .amount(BigDecimal.valueOf(125.50))
                .type(TransactionType.EXPENSE)
                .description("Supermarket Groceries")
                .transactionDate(Instant.now())
                .paymentMethod(PaymentMethod.DEBIT_CARD)
                .notes("Weekly run")
                .build();
        transaction.setId(UUID.randomUUID());
    }

    @Test
    @DisplayName("Export transactions to CSV returns properly formatted CSV content")
    void exportTransactionsToCsv_ReturnsValidCsv() {
        when(transactionRepository.findAll(any(Specification.class), any(Sort.class)))
                .thenReturn(List.of(transaction));

        byte[] csvBytes = reportService.exportTransactionsToCsv(userId, null, null, null);

        assertNotNull(csvBytes);
        assertTrue(csvBytes.length > 0);

        String csvString = new String(csvBytes, StandardCharsets.UTF_8);
        assertTrue(csvString.contains("Transaction ID"));
        assertTrue(csvString.contains("Account"));
        assertTrue(csvString.contains("Amount"));
        assertTrue(csvString.contains("Supermarket Groceries"));
        assertTrue(csvString.contains("125.50"));
        assertTrue(csvString.contains("Checking Account"));
    }

    @Test
    @DisplayName("Export account statement to PDF produces valid PDF document")
    void exportStatementToPdf_ReturnsValidPdf() {
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(accountRepository.findByIdAndUserId(accountId, userId)).thenReturn(Optional.of(account));
        when(transactionRepository.findAll(any(Specification.class), any(Sort.class)))
                .thenReturn(List.of(transaction));

        byte[] pdfBytes = reportService.exportStatementToPdf(userId, accountId, null, null);

        assertNotNull(pdfBytes);
        assertTrue(pdfBytes.length > 0);

        // Verify PDF Header magic bytes "%PDF-"
        String header = new String(pdfBytes, 0, Math.min(pdfBytes.length, 5), StandardCharsets.US_ASCII);
        assertEquals("%PDF-", header);
    }

    @Test
    @DisplayName("Export monthly financial report to PDF produces valid PDF document")
    void exportMonthlyReportToPdf_ReturnsValidPdf() {
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(transactionRepository.sumAmountByTypeAndDateRange(eq(userId), eq(TransactionType.INCOME), any(Instant.class), any(Instant.class)))
                .thenReturn(BigDecimal.valueOf(4000.00));
        when(transactionRepository.sumAmountByTypeAndDateRange(eq(userId), eq(TransactionType.EXPENSE), any(Instant.class), any(Instant.class)))
                .thenReturn(BigDecimal.valueOf(2500.00));
        when(budgetRepository.findAllByUserIdAndPeriodMonthAndPeriodYear(eq(userId), eq(9), eq(2026)))
                .thenReturn(Collections.emptyList());
        when(transactionRepository.findAll(any(Specification.class), any(Sort.class)))
                .thenReturn(List.of(transaction));

        byte[] pdfBytes = reportService.exportMonthlyReportToPdf(userId, 9, 2026);

        assertNotNull(pdfBytes);
        assertTrue(pdfBytes.length > 0);

        // Verify PDF Header magic bytes "%PDF-"
        String header = new String(pdfBytes, 0, Math.min(pdfBytes.length, 5), StandardCharsets.US_ASCII);
        assertEquals("%PDF-", header);
    }
}
