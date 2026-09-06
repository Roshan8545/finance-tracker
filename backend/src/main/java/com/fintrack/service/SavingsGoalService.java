package com.fintrack.service;

import com.fintrack.dto.request.GoalContributionRequest;
import com.fintrack.dto.request.SavingsGoalRequest;
import com.fintrack.dto.response.GoalContributionResponse;
import com.fintrack.dto.response.SavingsGoalResponse;
import com.fintrack.entity.enums.GoalStatus;

import java.util.List;
import java.util.UUID;

public interface SavingsGoalService {

    SavingsGoalResponse createGoal(UUID userId, SavingsGoalRequest request);

    SavingsGoalResponse updateGoal(UUID userId, UUID goalId, SavingsGoalRequest request);

    SavingsGoalResponse getGoalById(UUID userId, UUID goalId);

    List<SavingsGoalResponse> getGoals(UUID userId, GoalStatus status);

    void deleteGoal(UUID userId, UUID goalId);

    GoalContributionResponse addContribution(UUID userId, UUID goalId, GoalContributionRequest request);

    List<GoalContributionResponse> getGoalContributions(UUID userId, UUID goalId);
}
