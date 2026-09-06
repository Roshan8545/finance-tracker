package com.fintrack.service;

import com.fintrack.dto.response.CashFlowMonthlyResponse;
import com.fintrack.dto.response.CategorySpendingResponse;
import com.fintrack.dto.response.DashboardSummaryResponse;
import com.fintrack.dto.response.FinancialHealthScoreResponse;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface AnalyticsService {

    DashboardSummaryResponse getDashboardSummary(UUID userId);

    List<CashFlowMonthlyResponse> getCashFlowHistory(UUID userId, int months);

    List<CategorySpendingResponse> getCategorySpendingBreakdown(UUID userId, Instant startDate, Instant endDate);

    FinancialHealthScoreResponse getFinancialHealthScore(UUID userId);
}
