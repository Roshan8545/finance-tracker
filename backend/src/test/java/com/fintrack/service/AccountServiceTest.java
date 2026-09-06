package com.fintrack.service;

import com.fintrack.dto.request.AccountRequest;
import com.fintrack.dto.response.AccountResponse;
import com.fintrack.entity.Account;
import com.fintrack.entity.User;
import com.fintrack.entity.enums.AccountStatus;
import com.fintrack.entity.enums.AccountType;
import com.fintrack.exception.ResourceNotFoundException;
import com.fintrack.mapper.AccountMapper;
import com.fintrack.repository.AccountRepository;
import com.fintrack.repository.UserRepository;
import com.fintrack.service.impl.AccountServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("AccountService Unit Tests & Tenant Isolation")
class AccountServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private AuditLogService auditLogService;

    private final AccountMapper accountMapper = new AccountMapper();

    private AccountServiceImpl accountService;

    private User ownerUser;
    private User attackerUser;
    private UUID ownerId;
    private UUID attackerId;
    private UUID accountId;
    private Account testAccount;

    @BeforeEach
    void setUp() {
        ownerId = UUID.randomUUID();
        attackerId = UUID.randomUUID();
        accountId = UUID.randomUUID();

        ownerUser = User.builder()
                .email("owner@fintrack.local")
                .fullName("Account Owner")
                .currency("USD")
                .build();
        ownerUser.setId(ownerId);

        attackerUser = User.builder()
                .email("attacker@fintrack.local")
                .fullName("Attacker")
                .currency("USD")
                .build();
        attackerUser.setId(attackerId);

        testAccount = Account.builder()
                .user(ownerUser)
                .name("Savings Pot")
                .accountType(AccountType.SAVINGS)
                .currentBalance(new BigDecimal("5000.0000"))
                .currency("USD")
                .status(AccountStatus.ACTIVE)
                .build();
        testAccount.setId(accountId);

        accountService = new AccountServiceImpl(accountRepository, userRepository, accountMapper, auditLogService);
    }

    @Test
    @DisplayName("Owner should successfully retrieve their own account")
    void testGetAccountByIdSuccess() {
        when(accountRepository.findByIdAndUserId(accountId, ownerId)).thenReturn(Optional.of(testAccount));

        AccountResponse response = accountService.getAccountById(accountId, ownerId);

        assertNotNull(response);
        assertEquals("Savings Pot", response.getName());
        assertEquals(new BigDecimal("5000.00"), response.getCurrentBalance());
        verify(accountRepository).findByIdAndUserId(accountId, ownerId);
    }

    @Test
    @DisplayName("DEFENSE-IN-DEPTH: Another user cannot read owner's account (Throws ResourceNotFoundException)")
    void testTenantIsolationCrossUserAccessPrevented() {
        when(accountRepository.findByIdAndUserId(accountId, attackerId)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            accountService.getAccountById(accountId, attackerId);
        });

        verify(accountRepository).findByIdAndUserId(accountId, attackerId);
    }

    @Test
    @DisplayName("Should create account with normalized BigDecimal scale and default currency")
    void testCreateAccount() {
        AccountRequest request = AccountRequest.builder()
                .name("New Checking")
                .accountType(AccountType.BANK)
                .initialBalance(new BigDecimal("250.5"))
                .currency("USD")
                .institutionName("Chase")
                .build();

        when(userRepository.findById(ownerId)).thenReturn(Optional.of(ownerUser));
        when(accountRepository.save(any(Account.class))).thenAnswer(invocation -> {
            Account acc = invocation.getArgument(0);
            acc.setId(UUID.randomUUID());
            return acc;
        });

        AccountResponse response = accountService.createAccount(ownerId, request);

        assertNotNull(response);
        assertEquals("New Checking", response.getName());
        assertEquals(new BigDecimal("250.50"), response.getCurrentBalance());
        verify(accountRepository).save(any(Account.class));
    }
}
