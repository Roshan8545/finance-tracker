package com.fintrack.service;

import com.fintrack.dto.request.TransactionRequest;
import com.fintrack.dto.response.CsvImportResponse;
import com.fintrack.entity.Category;
import com.fintrack.entity.enums.CategoryType;
import com.fintrack.entity.enums.TransactionType;
import com.fintrack.exception.BadRequestException;
import com.fintrack.repository.AccountRepository;
import com.fintrack.repository.CategoryRepository;
import com.fintrack.repository.TransactionRepository;
import com.fintrack.service.impl.CsvImportServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("CsvImportService Unit Tests")
class CsvImportServiceTest {

    @Mock
    private AccountRepository accountRepository;
    @Mock
    private CategoryRepository categoryRepository;
    @Mock
    private TransactionRepository transactionRepository;
    @Mock
    private TransactionService transactionService;

    private CsvImportServiceImpl csvImportService;
    private UUID userId;
    private UUID accountId;
    private UUID foodCategoryId;

    @BeforeEach
    void setUp() {
        csvImportService = new CsvImportServiceImpl(
                accountRepository, categoryRepository, transactionRepository, transactionService);
        userId = UUID.randomUUID();
        accountId = UUID.randomUUID();
        foodCategoryId = UUID.randomUUID();
    }

    @Test
    @DisplayName("Imports valid rows, matches categories, and skips duplicates")
    void importTransactionsCsv_HandlesDuplicatesAndCategories() {
        when(accountRepository.existsByIdAndUserId(accountId, userId)).thenReturn(true);

        Category food = Category.builder()
                .name("Groceries")
                .type(CategoryType.EXPENSE)
                .isSystemDefault(true)
                .build();
        food.setId(foodCategoryId);
        when(categoryRepository.findAllAvailableForUser(userId)).thenReturn(List.of(food));

        when(transactionRepository.existsByUserIdAndAccountIdAndTransactionDateAndAmountAndDescriptionIgnoreCase(
                eq(userId), eq(accountId), any(), eq(new BigDecimal("45.50")), eq("Trader Joes")))
                .thenReturn(false);
        when(transactionRepository.existsByUserIdAndAccountIdAndTransactionDateAndAmountAndDescriptionIgnoreCase(
                eq(userId), eq(accountId), any(), eq(new BigDecimal("12.00")), eq("Coffee")))
                .thenReturn(true);

        String csv = "Date,Type,Category,Amount,Description\n"
                + "2026-09-10,EXPENSE,Groceries,45.50,Trader Joes\n"
                + "2026-09-11,EXPENSE,Groceries,12.00,Coffee\n"
                + "bad-date,EXPENSE,Groceries,5.00,Broken Row\n";

        MockMultipartFile file = new MockMultipartFile(
                "file", "transactions.csv", "text/csv", csv.getBytes(StandardCharsets.UTF_8));

        CsvImportResponse response = csvImportService.importTransactionsCsv(userId, accountId, file);

        assertEquals(1, response.getImportedCount());
        assertEquals(1, response.getSkippedDuplicates());
        assertEquals(1, response.getErrors().size());

        ArgumentCaptor<TransactionRequest> captor = ArgumentCaptor.forClass(TransactionRequest.class);
        verify(transactionService, times(1)).createTransaction(eq(userId), captor.capture());
        TransactionRequest saved = captor.getValue();
        assertEquals(TransactionType.EXPENSE, saved.getType());
        assertEquals(foodCategoryId, saved.getCategoryId());
        assertEquals(new BigDecimal("45.50"), saved.getAmount());
    }

    @Test
    @DisplayName("Rejects empty CSV upload")
    void importTransactionsCsv_RejectsEmptyFile() {
        MockMultipartFile empty = new MockMultipartFile("file", "empty.csv", "text/csv", new byte[0]);
        assertThrows(BadRequestException.class,
                () -> csvImportService.importTransactionsCsv(userId, accountId, empty));
    }
}
