package com.fintrack.controller;

import com.fintrack.dto.response.ApiResponse;
import com.fintrack.repository.AccountRepository;
import com.fintrack.repository.AuditLogRepository;
import com.fintrack.repository.TransactionRepository;
import com.fintrack.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final UserRepository userRepository;
    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final AuditLogRepository auditLogRepository;

    public AdminController(
            UserRepository userRepository,
            AccountRepository accountRepository,
            TransactionRepository transactionRepository,
            AuditLogRepository auditLogRepository) {
        this.userRepository = userRepository;
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
        this.auditLogRepository = auditLogRepository;
    }

    @GetMapping("/overview")
    public ResponseEntity<ApiResponse<Map<String, Long>>> getOverview() {
        Map<String, Long> stats = Map.of(
                "totalUsers", userRepository.count(),
                "totalAccounts", accountRepository.count(),
                "totalTransactions", transactionRepository.count(),
                "totalAuditLogs", auditLogRepository.count()
        );
        return ResponseEntity.ok(ApiResponse.success(stats));
    }
}
