package com.fintrack.repository;

import com.fintrack.entity.Budget;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface BudgetRepository extends JpaRepository<Budget, UUID> {

    Optional<Budget> findByIdAndUserId(UUID id, UUID userId);

    Optional<Budget> findByUserIdAndCategoryIdAndPeriodMonthAndPeriodYear(UUID userId, UUID categoryId, int month, int year);

    List<Budget> findAllByUserIdAndPeriodMonthAndPeriodYear(UUID userId, int month, int year);

    boolean existsByUserIdAndCategoryIdAndPeriodMonthAndPeriodYear(UUID userId, UUID categoryId, int month, int year);
}
