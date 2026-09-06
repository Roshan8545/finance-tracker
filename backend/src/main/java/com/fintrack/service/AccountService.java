package com.fintrack.service;

import com.fintrack.dto.request.AccountRequest;
import com.fintrack.dto.response.AccountResponse;
import com.fintrack.entity.enums.AccountStatus;

import java.util.List;
import java.util.UUID;

public interface AccountService {

    AccountResponse createAccount(UUID userId, AccountRequest request);

    AccountResponse getAccountById(UUID accountId, UUID userId);

    List<AccountResponse> getAllAccounts(UUID userId);

    List<AccountResponse> getAccountsByStatus(UUID userId, AccountStatus status);

    AccountResponse updateAccount(UUID accountId, UUID userId, AccountRequest request);

    void archiveAccount(UUID accountId, UUID userId);

    void deleteAccount(UUID accountId, UUID userId);
}
