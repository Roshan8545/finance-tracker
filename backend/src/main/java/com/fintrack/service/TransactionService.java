package com.fintrack.service;

import com.fintrack.dto.request.TransactionRequest;
import com.fintrack.dto.response.TransactionResponse;
import com.fintrack.entity.enums.TransactionType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public interface TransactionService {

    TransactionResponse createTransaction(UUID userId, TransactionRequest request);

    TransactionResponse getTransactionById(UUID transactionId, UUID userId);

    Page<TransactionResponse> getTransactions(
            UUID userId,
            TransactionType type,
            UUID categoryId,
            UUID accountId,
            Instant fromDate,
            Instant toDate,
            BigDecimal minAmount,
            BigDecimal maxAmount,
            String search,
            Pageable pageable);

    TransactionResponse updateTransaction(UUID transactionId, UUID userId, TransactionRequest request);

    void deleteTransaction(UUID transactionId, UUID userId);
}
