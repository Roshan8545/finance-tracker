package com.fintrack.mapper;

import com.fintrack.dto.response.TransactionResponse;
import com.fintrack.entity.Transaction;
import com.fintrack.util.MoneyUtils;
import org.springframework.stereotype.Component;

@Component
public class TransactionMapper {

    public TransactionResponse toResponse(Transaction tx) {
        if (tx == null) {
            return null;
        }

        return TransactionResponse.builder()
                .id(tx.getId())
                .accountId(tx.getAccount() != null ? tx.getAccount().getId() : null)
                .accountName(tx.getAccount() != null ? tx.getAccount().getName() : null)
                .categoryId(tx.getCategory() != null ? tx.getCategory().getId() : null)
                .categoryName(tx.getCategory() != null ? tx.getCategory().getName() : null)
                .targetAccountId(tx.getTargetAccount() != null ? tx.getTargetAccount().getId() : null)
                .targetAccountName(tx.getTargetAccount() != null ? tx.getTargetAccount().getName() : null)
                .amount(MoneyUtils.roundForDisplay(tx.getAmount()))
                .type(tx.getType())
                .description(tx.getDescription())
                .transactionDate(tx.getTransactionDate())
                .paymentMethod(tx.getPaymentMethod())
                .notes(tx.getNotes())
                .createdAt(tx.getCreatedAt())
                .build();
    }
}
