package com.fintrack.repository;

import com.fintrack.entity.Account;
import com.fintrack.entity.enums.AccountStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AccountRepository extends JpaRepository<Account, UUID> {

    Optional<Account> findByIdAndUserId(UUID id, UUID userId);

    List<Account> findAllByUserIdOrderByCreatedAtDesc(UUID userId);

    List<Account> findAllByUserIdAndStatusOrderByCreatedAtDesc(UUID userId, AccountStatus status);

    boolean existsByIdAndUserId(UUID id, UUID userId);

    @Query("SELECT COALESCE(SUM(a.currentBalance), 0) FROM Account a " +
           "WHERE a.user.id = :userId AND a.status = 'ACTIVE' AND a.accountType != 'CREDIT_CARD'")
    BigDecimal sumTotalAssets(@Param("userId") UUID userId);

    @Query("SELECT COALESCE(SUM(a.currentBalance), 0) FROM Account a " +
           "WHERE a.user.id = :userId AND a.status = 'ACTIVE' AND a.accountType = 'CREDIT_CARD'")
    BigDecimal sumTotalLiabilities(@Param("userId") UUID userId);

    @Query("SELECT COALESCE(SUM(CASE WHEN a.accountType = 'CREDIT_CARD' THEN -a.currentBalance ELSE a.currentBalance END), 0) " +
           "FROM Account a WHERE a.user.id = :userId AND a.status = 'ACTIVE'")
    BigDecimal sumNetWorth(@Param("userId") UUID userId);
}
