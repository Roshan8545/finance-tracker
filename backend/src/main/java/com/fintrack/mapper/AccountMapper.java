package com.fintrack.mapper;

import com.fintrack.dto.response.AccountResponse;
import com.fintrack.entity.Account;
import com.fintrack.util.MoneyUtils;
import org.springframework.stereotype.Component;

@Component
public class AccountMapper {

    public AccountResponse toResponse(Account account) {
        if (account == null) {
            return null;
        }

        return AccountResponse.builder()
                .id(account.getId())
                .name(account.getName())
                .accountType(account.getAccountType())
                .currentBalance(MoneyUtils.roundForDisplay(account.getCurrentBalance()))
                .currency(account.getCurrency())
                .institutionName(account.getInstitutionName())
                .status(account.getStatus())
                .createdAt(account.getCreatedAt())
                .updatedAt(account.getUpdatedAt())
                .build();
    }
}
