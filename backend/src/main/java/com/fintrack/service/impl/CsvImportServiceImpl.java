package com.fintrack.service.impl;

import com.fintrack.dto.request.TransactionRequest;
import com.fintrack.dto.response.CsvImportResponse;
import com.fintrack.entity.Category;
import com.fintrack.entity.enums.PaymentMethod;
import com.fintrack.entity.enums.TransactionType;
import com.fintrack.exception.BadRequestException;
import com.fintrack.exception.ResourceNotFoundException;
import com.fintrack.repository.AccountRepository;
import com.fintrack.repository.CategoryRepository;
import com.fintrack.repository.TransactionRepository;
import com.fintrack.service.CsvImportService;
import com.fintrack.service.TransactionService;
import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvValidationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;

@Service
public class CsvImportServiceImpl implements CsvImportService {

    private static final Logger log = LoggerFactory.getLogger(CsvImportServiceImpl.class);
    private static final DateTimeFormatter EXPORT_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss").withZone(ZoneOffset.UTC);

    private final AccountRepository accountRepository;
    private final CategoryRepository categoryRepository;
    private final TransactionRepository transactionRepository;
    private final TransactionService transactionService;

    public CsvImportServiceImpl(
            AccountRepository accountRepository,
            CategoryRepository categoryRepository,
            TransactionRepository transactionRepository,
            TransactionService transactionService) {
        this.accountRepository = accountRepository;
        this.categoryRepository = categoryRepository;
        this.transactionRepository = transactionRepository;
        this.transactionService = transactionService;
    }

    @Override
    public CsvImportResponse importTransactionsCsv(UUID userId, UUID accountId, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("CSV file is empty or missing");
        }
        if (!accountRepository.existsByIdAndUserId(accountId, userId)) {
            throw new ResourceNotFoundException("Account", "id", accountId);
        }

        Map<String, UUID> categoryByName = new HashMap<>();
        for (Category c : categoryRepository.findAllAvailableForUser(userId)) {
            categoryByName.put(c.getName().trim().toLowerCase(Locale.ROOT), c.getId());
        }

        int imported = 0;
        int skipped = 0;
        List<String> errors = new ArrayList<>();

        try (CSVReader reader = new CSVReader(new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
            String[] headerRow = reader.readNext();
            if (headerRow == null || headerRow.length == 0) {
                throw new BadRequestException("CSV file has no header row");
            }

            Map<String, Integer> colIndex = buildHeaderIndex(headerRow);
            Integer dateIdx = findFirst(colIndex, "date (utc)", "date", "transaction date", "transactiondate");
            Integer amountIdx = findFirst(colIndex, "amount");
            Integer descIdx = findFirst(colIndex, "description", "memo", "narration");
            Integer typeIdx = findFirst(colIndex, "type", "transaction type");
            Integer categoryIdx = findFirst(colIndex, "category");
            Integer notesIdx = findFirst(colIndex, "notes", "note");
            Integer methodIdx = findFirst(colIndex, "payment method", "paymentmethod");

            if (dateIdx == null || amountIdx == null || descIdx == null) {
                throw new BadRequestException("CSV must contain at least Date, Amount, and Description columns");
            }

            String[] row;
            int rowNumber = 1;
            while ((row = reader.readNext()) != null) {
                rowNumber++;
                if (isBlankRow(row)) {
                    continue;
                }
                try {
                    String rawDate = valueAt(row, dateIdx);
                    String rawAmount = valueAt(row, amountIdx);
                    String description = valueAt(row, descIdx);
                    String rawType = valueAt(row, typeIdx);
                    String rawCategory = valueAt(row, categoryIdx);
                    String notes = valueAt(row, notesIdx);
                    String rawMethod = valueAt(row, methodIdx);

                    if (description.isBlank()) {
                        errors.add("Row " + rowNumber + ": missing description");
                        continue;
                    }

                    Instant txDate = parseInstant(rawDate);
                    BigDecimal parsedAmount = new BigDecimal(rawAmount.replaceAll("[,\\s]", ""))
                            .setScale(4, RoundingMode.HALF_UP);

                    TransactionType type = resolveType(rawType, parsedAmount);
                    BigDecimal absAmount = parsedAmount.abs().setScale(2, RoundingMode.HALF_UP);
                    if (absAmount.compareTo(new BigDecimal("0.01")) < 0) {
                        errors.add("Row " + rowNumber + ": amount must be greater than zero");
                        continue;
                    }

                    if (transactionRepository.existsByUserIdAndAccountIdAndTransactionDateAndAmountAndDescriptionIgnoreCase(
                            userId, accountId, txDate, absAmount, description)) {
                        skipped++;
                        continue;
                    }

                    UUID categoryId = null;
                    if (!rawCategory.isBlank()) {
                        categoryId = categoryByName.get(rawCategory.trim().toLowerCase(Locale.ROOT));
                    }

                    PaymentMethod paymentMethod = resolvePaymentMethod(rawMethod);

                    TransactionRequest request = TransactionRequest.builder()
                            .accountId(accountId)
                            .categoryId(type != TransactionType.TRANSFER ? categoryId : null)
                            .type(type)
                            .amount(absAmount)
                            .description(description.length() > 255 ? description.substring(0, 255) : description)
                            .transactionDate(txDate)
                            .paymentMethod(paymentMethod)
                            .notes(notes.isBlank() ? "Imported via CSV" : notes)
                            .build();

                    transactionService.createTransaction(userId, request);
                    imported++;
                } catch (Exception ex) {
                    errors.add("Row " + rowNumber + ": " + ex.getMessage());
                }
            }
        } catch (IOException | CsvValidationException e) {
            log.error("Failed reading CSV import for user {}", userId, e);
            throw new BadRequestException("Could not parse CSV file: " + e.getMessage());
        }

        return new CsvImportResponse(imported, skipped, errors);
    }

    private Map<String, Integer> buildHeaderIndex(String[] headerRow) {
        Map<String, Integer> map = new HashMap<>();
        for (int i = 0; i < headerRow.length; i++) {
            if (headerRow[i] != null) {
                String clean = headerRow[i].replace("\uFEFF", "").trim().toLowerCase(Locale.ROOT);
                map.put(clean, i);
            }
        }
        return map;
    }

    private Integer findFirst(Map<String, Integer> index, String... candidates) {
        for (String c : candidates) {
            if (index.containsKey(c)) {
                return index.get(c);
            }
        }
        return null;
    }

    private String valueAt(String[] row, Integer idx) {
        if (idx == null || idx < 0 || idx >= row.length || row[idx] == null) {
            return "";
        }
        return row[idx].trim();
    }

    private boolean isBlankRow(String[] row) {
        for (String cell : row) {
            if (cell != null && !cell.trim().isEmpty()) {
                return false;
            }
        }
        return true;
    }

    private Instant parseInstant(String raw) {
        if (raw.isBlank()) {
            throw new IllegalArgumentException("missing date");
        }
        try {
            return Instant.parse(raw);
        } catch (DateTimeParseException ignored) {
        }
        try {
            return LocalDateTime.from(EXPORT_FORMAT.parse(raw)).toInstant(ZoneOffset.UTC);
        } catch (DateTimeParseException ignored) {
        }
        try {
            return LocalDate.parse(raw).atStartOfDay(ZoneOffset.UTC).toInstant();
        } catch (DateTimeParseException ignored) {
        }
        throw new IllegalArgumentException("unrecognized date format '" + raw + "'");
    }

    private TransactionType resolveType(String rawType, BigDecimal parsedAmount) {
        if (!rawType.isBlank()) {
            String upper = rawType.trim().toUpperCase(Locale.ROOT);
            if (upper.startsWith("INC") || upper.equals("CREDIT")) {
                return TransactionType.INCOME;
            }
            if (upper.startsWith("TRANS")) {
                return TransactionType.TRANSFER;
            }
            if (upper.startsWith("EXP") || upper.equals("DEBIT")) {
                return TransactionType.EXPENSE;
            }
        }
        return parsedAmount.signum() < 0 ? TransactionType.EXPENSE : TransactionType.INCOME;
    }

    private PaymentMethod resolvePaymentMethod(String raw) {
        if (raw.isBlank()) {
            return PaymentMethod.OTHER;
        }
        try {
            return PaymentMethod.valueOf(raw.trim().toUpperCase(Locale.ROOT).replace(" ", "_"));
        } catch (IllegalArgumentException e) {
            return PaymentMethod.OTHER;
        }
    }
}
