package com.fintrack.service;

import com.fintrack.dto.request.BudgetRequest;
import com.fintrack.dto.response.BudgetResponse;

import java.util.List;
import java.util.UUID;

public interface BudgetService {

    BudgetResponse createBudget(UUID userId, BudgetRequest request);

    BudgetResponse updateBudget(UUID userId, UUID budgetId, BudgetRequest request);

    BudgetResponse getBudgetById(UUID userId, UUID budgetId);

    List<BudgetResponse> getBudgets(UUID userId, Integer month, Integer year);

    void deleteBudget(UUID userId, UUID budgetId);
}
