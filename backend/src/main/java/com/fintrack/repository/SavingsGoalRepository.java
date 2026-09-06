package com.fintrack.repository;

import com.fintrack.entity.SavingsGoal;
import com.fintrack.entity.enums.GoalStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface SavingsGoalRepository extends JpaRepository<SavingsGoal, UUID> {

    Optional<SavingsGoal> findByIdAndUserId(UUID id, UUID userId);

    List<SavingsGoal> findAllByUserIdOrderByTargetDateAsc(UUID userId);

    List<SavingsGoal> findAllByUserIdAndStatusOrderByTargetDateAsc(UUID userId, GoalStatus status);
}
