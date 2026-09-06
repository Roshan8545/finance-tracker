package com.fintrack.controller;

import com.fintrack.dto.response.*;
import com.fintrack.security.UserDetailsImpl;
import com.fintrack.service.AnalyticsService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/v1/analytics")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    public AnalyticsController(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse<DashboardSummaryResponse>> getDashboardSummary(
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        DashboardSummaryResponse response = analyticsService.getDashboardSummary(userDetails.getId());
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/cash-flow")
    public ResponseEntity<ApiResponse<List<CashFlowMonthlyResponse>>> getCashFlowHistory(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @RequestParam(defaultValue = "6") int months) {
        List<CashFlowMonthlyResponse> response = analyticsService.getCashFlowHistory(userDetails.getId(), months);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/category-spending")
    public ResponseEntity<ApiResponse<List<CategorySpendingResponse>>> getCategorySpending(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant endDate) {
        List<CategorySpendingResponse> response = analyticsService.getCategorySpendingBreakdown(userDetails.getId(), startDate, endDate);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/health-score")
    public ResponseEntity<ApiResponse<FinancialHealthScoreResponse>> getFinancialHealthScore(
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        FinancialHealthScoreResponse response = analyticsService.getFinancialHealthScore(userDetails.getId());
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
