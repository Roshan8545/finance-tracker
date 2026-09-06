package com.fintrack.mapper;

import com.fintrack.dto.response.RecurringTransactionResponse;
import com.fintrack.entity.RecurringTransaction;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
public class RecurringTransactionMapper {

    public RecurringTransactionResponse toResponse(RecurringTransaction rt) {
        if (rt == null) {
            return null;
        }

        BigDecimal amount = rt.getAmount() != null ? rt.getAmount().setScale(2, RoundingMode.HALF_UP) : BigDecimal.ZERO;

        return RecurringTransactionResponse.builder()
                .id(rt.getId())
                .accountId(rt.getAccount() != null ? rt.getAccount().getId() : null)
                .accountName(rt.getAccount() != null ? rt.getAccount().getName() : null)
                .categoryId(rt.getCategory() != null ? rt.getCategory().getId() : null)
                .categoryName(rt.getCategory() != null ? rt.getCategory().getName() : null)
                .amount(amount)
                .type(rt.getType())
                .description(rt.getDescription())
                .frequency(rt.getFrequency())
                .startDate(rt.getStartDate())
                .nextRunDate(rt.getNextRunDate())
                .endDate(rt.getEndDate())
                .isActive(rt.isActive())
                .lastProcessedAt(rt.getLastProcessedAt())
                .createdAt(rt.getCreatedAt())
                .updatedAt(rt.getUpdatedAt())
                .build();
    }
}
