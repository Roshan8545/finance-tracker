package com.fintrack.controller;

import com.fintrack.dto.request.RecurringTransactionRequest;
import com.fintrack.dto.response.ApiResponse;
import com.fintrack.dto.response.RecurringTransactionResponse;
import com.fintrack.security.UserDetailsImpl;
import com.fintrack.service.RecurringTransactionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/recurring")
public class RecurringTransactionController {

    private final RecurringTransactionService recurringTransactionService;

    public RecurringTransactionController(RecurringTransactionService recurringTransactionService) {
        this.recurringTransactionService = recurringTransactionService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<RecurringTransactionResponse>> createRecurringTransaction(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @Valid @RequestBody RecurringTransactionRequest request) {
        RecurringTransactionResponse response = recurringTransactionService.createRecurringTransaction(userDetails.getId(), request);
        return new ResponseEntity<>(ApiResponse.success("Recurring transaction schedule created", response), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<RecurringTransactionResponse>> updateRecurringTransaction(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @PathVariable UUID id,
            @Valid @RequestBody RecurringTransactionRequest request) {
        RecurringTransactionResponse response = recurringTransactionService.updateRecurringTransaction(userDetails.getId(), id, request);
        return ResponseEntity.ok(ApiResponse.success("Recurring transaction schedule updated", response));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<RecurringTransactionResponse>> getRecurringTransactionById(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @PathVariable UUID id) {
        RecurringTransactionResponse response = recurringTransactionService.getRecurringTransactionById(userDetails.getId(), id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<RecurringTransactionResponse>>> getRecurringTransactions(
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        List<RecurringTransactionResponse> responses = recurringTransactionService.getRecurringTransactions(userDetails.getId());
        return ResponseEntity.ok(ApiResponse.success(responses));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteRecurringTransaction(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @PathVariable UUID id) {
        recurringTransactionService.deleteRecurringTransaction(userDetails.getId(), id);
        return ResponseEntity.ok(ApiResponse.success("Recurring transaction deleted successfully", null));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiResponse<RecurringTransactionResponse>> toggleStatus(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @PathVariable UUID id,
            @RequestParam boolean active) {
        RecurringTransactionResponse response = recurringTransactionService.toggleActiveStatus(userDetails.getId(), id, active);
        return ResponseEntity.ok(ApiResponse.success("Status updated", response));
    }

    @PostMapping("/process")
    public ResponseEntity<ApiResponse<Map<String, Integer>>> triggerProcessing(
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        int processed = recurringTransactionService.processDueRecurringTransactions();
        return ResponseEntity.ok(ApiResponse.success("Recurring transactions processed", Map.of("processedCount", processed)));
    }
}
