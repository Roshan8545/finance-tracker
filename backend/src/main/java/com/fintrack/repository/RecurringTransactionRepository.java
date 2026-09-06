package com.fintrack.repository;

import com.fintrack.entity.RecurringTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RecurringTransactionRepository extends JpaRepository<RecurringTransaction, UUID> {

    Optional<RecurringTransaction> findByIdAndUserId(UUID id, UUID userId);

    List<RecurringTransaction> findAllByUserIdOrderByStartDateDesc(UUID userId);

    List<RecurringTransaction> findAllByNextRunDateLessThanEqualAndIsActiveTrue(LocalDate date);
}
