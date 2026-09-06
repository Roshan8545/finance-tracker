package com.fintrack.service;

import java.time.Instant;
import java.util.UUID;

public interface ReportService {

    byte[] exportTransactionsToCsv(UUID userId, Instant startDate, Instant endDate, UUID accountId);

    byte[] exportStatementToPdf(UUID userId, UUID accountId, Instant startDate, Instant endDate);

    byte[] exportMonthlyReportToPdf(UUID userId, int month, int year);
}
