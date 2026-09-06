package com.fintrack.specification;

import com.fintrack.entity.Transaction;
import com.fintrack.entity.enums.TransactionType;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Dynamic JPA Specification for filtering transactions with strict tenant isolation.
 */
public class TransactionSpecification {

    public static Specification<Transaction> withFilters(
            UUID userId,
            TransactionType type,
            UUID categoryId,
            UUID accountId,
            Instant fromDate,
            Instant toDate,
            BigDecimal minAmount,
            BigDecimal maxAmount,
            String search) {

        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            // 1. Mandatory Tenant Isolation Boundary
            predicates.add(criteriaBuilder.equal(root.get("user").get("id"), userId));

            // 2. Transaction Type Filter
            if (type != null) {
                predicates.add(criteriaBuilder.equal(root.get("type"), type));
            }

            // 3. Category Filter
            if (categoryId != null) {
                predicates.add(criteriaBuilder.equal(root.get("category").get("id"), categoryId));
            }

            // 4. Account Filter (either source or target in a transfer)
            if (accountId != null) {
                Predicate sourceMatch = criteriaBuilder.equal(root.get("account").get("id"), accountId);
                Predicate targetMatch = criteriaBuilder.equal(root.get("targetAccount").get("id"), accountId);
                predicates.add(criteriaBuilder.or(sourceMatch, targetMatch));
            }

            // 5. Date Range Filters
            if (fromDate != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("transactionDate"), fromDate));
            }
            if (toDate != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("transactionDate"), toDate));
            }

            // 6. Amount Range Filters
            if (minAmount != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("amount"), minAmount));
            }
            if (maxAmount != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("amount"), maxAmount));
            }

            // 7. Substring Search
            if (search != null && !search.trim().isEmpty()) {
                String pattern = "%" + search.trim().toLowerCase() + "%";
                Predicate descMatch = criteriaBuilder.like(criteriaBuilder.lower(root.get("description")), pattern);
                Predicate notesMatch = criteriaBuilder.like(criteriaBuilder.lower(root.get("notes")), pattern);
                predicates.add(criteriaBuilder.or(descMatch, notesMatch));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
}
