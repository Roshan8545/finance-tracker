package com.fintrack.service;

import com.fintrack.dto.request.RecurringTransactionRequest;
import com.fintrack.dto.response.RecurringTransactionResponse;

import java.util.List;
import java.util.UUID;

public interface RecurringTransactionService {

    RecurringTransactionResponse createRecurringTransaction(UUID userId, RecurringTransactionRequest request);

    RecurringTransactionResponse updateRecurringTransaction(UUID userId, UUID id, RecurringTransactionRequest request);

    RecurringTransactionResponse getRecurringTransactionById(UUID userId, UUID id);

    List<RecurringTransactionResponse> getRecurringTransactions(UUID userId);

    void deleteRecurringTransaction(UUID userId, UUID id);

    RecurringTransactionResponse toggleActiveStatus(UUID userId, UUID id, boolean active);

    int processDueRecurringTransactions();
}
