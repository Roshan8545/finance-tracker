package com.fintrack.controller;

import com.fintrack.dto.request.TransactionRequest;
import com.fintrack.dto.response.ApiResponse;
import com.fintrack.dto.response.CsvImportResponse;
import com.fintrack.dto.response.TransactionResponse;
import com.fintrack.entity.enums.TransactionType;
import com.fintrack.security.UserDetailsImpl;
import com.fintrack.service.CsvImportService;
import com.fintrack.service.TransactionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@RestController
@RequestMapping("/transactions")
@Tag(name = "Transactions", description = "Transaction Ledger, Transfers, and Multi-Criteria Filtering")
public class TransactionController {

    private final TransactionService transactionService;
    private final CsvImportService csvImportService;

    public TransactionController(TransactionService transactionService, CsvImportService csvImportService) {
        this.transactionService = transactionService;
        this.csvImportService = csvImportService;
    }

    @PostMapping
    @Operation(summary = "Record a new transaction (Income, Expense, or Transfer)")
    public ResponseEntity<ApiResponse<TransactionResponse>> createTransaction(
            @AuthenticationPrincipal UserDetailsImpl currentUser,
            @Valid @RequestBody TransactionRequest request) {

        TransactionResponse response = transactionService.createTransaction(currentUser.getId(), request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Transaction recorded successfully", response));
    }

    @GetMapping
    @Operation(summary = "Search, filter, and paginate transactions")
    public ResponseEntity<ApiResponse<Page<TransactionResponse>>> getTransactions(
            @AuthenticationPrincipal UserDetailsImpl currentUser,
            @RequestParam(required = false) TransactionType type,
            @RequestParam(required = false) UUID categoryId,
            @RequestParam(required = false) UUID accountId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant to,
            @RequestParam(required = false) BigDecimal minAmount,
            @RequestParam(required = false) BigDecimal maxAmount,
            @RequestParam(required = false) String search,
            @PageableDefault(size = 20, sort = "transactionDate", direction = Sort.Direction.DESC) Pageable pageable) {

        Page<TransactionResponse> page = transactionService.getTransactions(
                currentUser.getId(), type, categoryId, accountId, from, to, minAmount, maxAmount, search, pageable
        );

        return ResponseEntity.ok(ApiResponse.success(page));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get transaction details by ID")
    public ResponseEntity<ApiResponse<TransactionResponse>> getTransactionById(
            @AuthenticationPrincipal UserDetailsImpl currentUser,
            @PathVariable UUID id) {

        TransactionResponse response = transactionService.getTransactionById(id, currentUser.getId());
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing transaction and reconcile account balances")
    public ResponseEntity<ApiResponse<TransactionResponse>> updateTransaction(
            @AuthenticationPrincipal UserDetailsImpl currentUser,
            @PathVariable UUID id,
            @Valid @RequestBody TransactionRequest request) {

        TransactionResponse updated = transactionService.updateTransaction(id, currentUser.getId(), request);
        return ResponseEntity.ok(ApiResponse.success("Transaction updated successfully", updated));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete transaction and reconcile account balance")
    public ResponseEntity<ApiResponse<Void>> deleteTransaction(
            @AuthenticationPrincipal UserDetailsImpl currentUser,
            @PathVariable UUID id) {

        transactionService.deleteTransaction(id, currentUser.getId());
        return ResponseEntity.ok(ApiResponse.success("Transaction deleted successfully", null));
    }

    @PostMapping(value = "/import/csv", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Import transactions from a CSV file with duplicate detection")
    public ResponseEntity<ApiResponse<CsvImportResponse>> importTransactionsCsv(
            @AuthenticationPrincipal UserDetailsImpl currentUser,
            @RequestParam UUID accountId,
            @RequestParam("file") MultipartFile file) {

        CsvImportResponse result = csvImportService.importTransactionsCsv(currentUser.getId(), accountId, file);
        return ResponseEntity.ok(ApiResponse.success("CSV import completed", result));
    }
}
