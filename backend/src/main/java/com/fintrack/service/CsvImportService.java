package com.fintrack.service;

import com.fintrack.dto.response.CsvImportResponse;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

public interface CsvImportService {

    CsvImportResponse importTransactionsCsv(UUID userId, UUID accountId, MultipartFile file);
}
