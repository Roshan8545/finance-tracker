package com.fintrack.service.impl;

import com.fintrack.dto.request.AccountRequest;
import com.fintrack.dto.response.AccountResponse;
import com.fintrack.entity.Account;
import com.fintrack.entity.User;
import com.fintrack.entity.enums.AccountStatus;
import com.fintrack.entity.enums.AuditAction;
import com.fintrack.exception.FinTrackException;
import com.fintrack.exception.ResourceNotFoundException;
import com.fintrack.mapper.AccountMapper;
import com.fintrack.repository.AccountRepository;
import com.fintrack.repository.UserRepository;
import com.fintrack.service.AccountService;
import com.fintrack.service.AuditLogService;
import com.fintrack.util.MoneyUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class AccountServiceImpl implements AccountService {

    private final AccountRepository accountRepository;
    private final UserRepository userRepository;
    private final AccountMapper accountMapper;
    private final AuditLogService auditLogService;

    public AccountServiceImpl(
            AccountRepository accountRepository,
            UserRepository userRepository,
            AccountMapper accountMapper,
            AuditLogService auditLogService) {
        this.accountRepository = accountRepository;
        this.userRepository = userRepository;
        this.accountMapper = accountMapper;
        this.auditLogService = auditLogService;
    }

    @Override
    @Transactional
    public AccountResponse createAccount(UUID userId, AccountRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        String currencyCode = request.getCurrency() != null ? request.getCurrency().toUpperCase() : user.getCurrency();
        if (!MoneyUtils.isValidCurrencyCode(currencyCode)) {
            throw new FinTrackException("Invalid ISO-4217 currency code: " + currencyCode);
        }

        BigDecimal initialBalance = request.getInitialBalance() != null
                ? MoneyUtils.roundForStorage(request.getInitialBalance())
                : BigDecimal.ZERO;

        Account account = Account.builder()
                .user(user)
                .name(request.getName().trim())
                .accountType(request.getAccountType())
                .currentBalance(initialBalance)
                .currency(currencyCode)
                .institutionName(request.getInstitutionName())
                .status(AccountStatus.ACTIVE)
                .build();

        Account saved = accountRepository.save(account);
        auditLogService.log(user, AuditAction.CREATE_ACCOUNT, "ACCOUNT", saved.getId().toString(),
                "Created account: " + saved.getName(), null, null, "SUCCESS");

        return accountMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public AccountResponse getAccountById(UUID accountId, UUID userId) {
        Account account = accountRepository.findByIdAndUserId(accountId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Account", "id", accountId));
        return accountMapper.toResponse(account);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AccountResponse> getAllAccounts(UUID userId) {
        return accountRepository.findAllByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(accountMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<AccountResponse> getAccountsByStatus(UUID userId, AccountStatus status) {
        return accountRepository.findAllByUserIdAndStatusOrderByCreatedAtDesc(userId, status).stream()
                .map(accountMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public AccountResponse updateAccount(UUID accountId, UUID userId, AccountRequest request) {
        Account account = accountRepository.findByIdAndUserId(accountId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Account", "id", accountId));

        account.setName(request.getName().trim());
        account.setAccountType(request.getAccountType());
        account.setInstitutionName(request.getInstitutionName());

        Account updated = accountRepository.save(account);
        auditLogService.log(account.getUser(), AuditAction.UPDATE_ACCOUNT, "ACCOUNT", accountId.toString(),
                "Updated account details: " + updated.getName(), null, null, "SUCCESS");

        return accountMapper.toResponse(updated);
    }

    @Override
    @Transactional
    public void archiveAccount(UUID accountId, UUID userId) {
        Account account = accountRepository.findByIdAndUserId(accountId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Account", "id", accountId));

        account.setStatus(AccountStatus.ARCHIVED);
        accountRepository.save(account);

        auditLogService.log(account.getUser(), AuditAction.UPDATE_ACCOUNT, "ACCOUNT", accountId.toString(),
                "Archived account: " + account.getName(), null, null, "SUCCESS");
    }

    @Override
    @Transactional
    public void deleteAccount(UUID accountId, UUID userId) {
        Account account = accountRepository.findByIdAndUserId(accountId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Account", "id", accountId));

        accountRepository.delete(account);
        auditLogService.log(account.getUser(), AuditAction.DELETE_ACCOUNT, "ACCOUNT", accountId.toString(),
                "Deleted account: " + account.getName(), null, null, "SUCCESS");
    }
}
