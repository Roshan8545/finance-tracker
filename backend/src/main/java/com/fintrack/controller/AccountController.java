package com.fintrack.controller;

import com.fintrack.dto.request.AccountRequest;
import com.fintrack.dto.response.AccountResponse;
import com.fintrack.dto.response.ApiResponse;
import com.fintrack.entity.enums.AccountStatus;
import com.fintrack.security.UserDetailsImpl;
import com.fintrack.service.AccountService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/accounts")
@Tag(name = "Accounts", description = "Financial Accounts & Wallets Management")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @PostMapping
    @Operation(summary = "Create a new financial account/wallet")
    public ResponseEntity<ApiResponse<AccountResponse>> createAccount(
            @AuthenticationPrincipal UserDetailsImpl currentUser,
            @Valid @RequestBody AccountRequest request) {

        AccountResponse response = accountService.createAccount(currentUser.getId(), request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Account created successfully", response));
    }

    @GetMapping
    @Operation(summary = "Get all financial accounts for current user")
    public ResponseEntity<ApiResponse<List<AccountResponse>>> getAllAccounts(
            @AuthenticationPrincipal UserDetailsImpl currentUser,
            @RequestParam(required = false) AccountStatus status) {

        List<AccountResponse> accounts = status != null
                ? accountService.getAccountsByStatus(currentUser.getId(), status)
                : accountService.getAllAccounts(currentUser.getId());

        return ResponseEntity.ok(ApiResponse.success(accounts));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get account details by ID")
    public ResponseEntity<ApiResponse<AccountResponse>> getAccountById(
            @AuthenticationPrincipal UserDetailsImpl currentUser,
            @PathVariable UUID id) {

        AccountResponse account = accountService.getAccountById(id, currentUser.getId());
        return ResponseEntity.ok(ApiResponse.success(account));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update account details")
    public ResponseEntity<ApiResponse<AccountResponse>> updateAccount(
            @AuthenticationPrincipal UserDetailsImpl currentUser,
            @PathVariable UUID id,
            @Valid @RequestBody AccountRequest request) {

        AccountResponse updated = accountService.updateAccount(id, currentUser.getId(), request);
        return ResponseEntity.ok(ApiResponse.success("Account updated successfully", updated));
    }

    @PatchMapping("/{id}/archive")
    @Operation(summary = "Archive an account")
    public ResponseEntity<ApiResponse<Void>> archiveAccount(
            @AuthenticationPrincipal UserDetailsImpl currentUser,
            @PathVariable UUID id) {

        accountService.archiveAccount(id, currentUser.getId());
        return ResponseEntity.ok(ApiResponse.success("Account archived successfully", null));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete an empty account")
    public ResponseEntity<ApiResponse<Void>> deleteAccount(
            @AuthenticationPrincipal UserDetailsImpl currentUser,
            @PathVariable UUID id) {

        accountService.deleteAccount(id, currentUser.getId());
        return ResponseEntity.ok(ApiResponse.success("Account deleted successfully", null));
    }
}
