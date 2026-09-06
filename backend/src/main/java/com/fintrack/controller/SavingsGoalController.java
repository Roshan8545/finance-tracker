package com.fintrack.controller;

import com.fintrack.dto.request.GoalContributionRequest;
import com.fintrack.dto.request.SavingsGoalRequest;
import com.fintrack.dto.response.ApiResponse;
import com.fintrack.dto.response.GoalContributionResponse;
import com.fintrack.dto.response.SavingsGoalResponse;
import com.fintrack.entity.enums.GoalStatus;
import com.fintrack.security.UserDetailsImpl;
import com.fintrack.service.SavingsGoalService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/goals")
public class SavingsGoalController {

    private final SavingsGoalService savingsGoalService;

    public SavingsGoalController(SavingsGoalService savingsGoalService) {
        this.savingsGoalService = savingsGoalService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<SavingsGoalResponse>> createGoal(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @Valid @RequestBody SavingsGoalRequest request) {
        SavingsGoalResponse response = savingsGoalService.createGoal(userDetails.getId(), request);
        return new ResponseEntity<>(ApiResponse.success("Savings goal created successfully", response), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<SavingsGoalResponse>> updateGoal(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @PathVariable UUID id,
            @Valid @RequestBody SavingsGoalRequest request) {
        SavingsGoalResponse response = savingsGoalService.updateGoal(userDetails.getId(), id, request);
        return ResponseEntity.ok(ApiResponse.success("Savings goal updated successfully", response));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<SavingsGoalResponse>> getGoalById(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @PathVariable UUID id) {
        SavingsGoalResponse response = savingsGoalService.getGoalById(userDetails.getId(), id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<SavingsGoalResponse>>> getGoals(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @RequestParam(required = false) GoalStatus status) {
        List<SavingsGoalResponse> responses = savingsGoalService.getGoals(userDetails.getId(), status);
        return ResponseEntity.ok(ApiResponse.success(responses));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteGoal(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @PathVariable UUID id) {
        savingsGoalService.deleteGoal(userDetails.getId(), id);
        return ResponseEntity.ok(ApiResponse.success("Savings goal deleted successfully", null));
    }

    @PostMapping("/{id}/contributions")
    public ResponseEntity<ApiResponse<GoalContributionResponse>> addContribution(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @PathVariable UUID id,
            @Valid @RequestBody GoalContributionRequest request) {
        GoalContributionResponse response = savingsGoalService.addContribution(userDetails.getId(), id, request);
        return new ResponseEntity<>(ApiResponse.success("Contribution recorded successfully", response), HttpStatus.CREATED);
    }

    @GetMapping("/{id}/contributions")
    public ResponseEntity<ApiResponse<List<GoalContributionResponse>>> getContributions(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @PathVariable UUID id) {
        List<GoalContributionResponse> responses = savingsGoalService.getGoalContributions(userDetails.getId(), id);
        return ResponseEntity.ok(ApiResponse.success(responses));
    }
}
