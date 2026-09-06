package com.fintrack.repository;

import com.fintrack.entity.GoalContribution;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface GoalContributionRepository extends JpaRepository<GoalContribution, UUID> {

    List<GoalContribution> findAllByGoalIdAndUserIdOrderByContributionDateDesc(UUID goalId, UUID userId);

    List<GoalContribution> findAllByUserIdOrderByContributionDateDesc(UUID userId);
}
