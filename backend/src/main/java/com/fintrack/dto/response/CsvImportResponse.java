package com.fintrack.dto.response;

import java.util.List;

public class CsvImportResponse {

    private int importedCount;
    private int skippedDuplicates;
    private List<String> errors;

    public CsvImportResponse() {
    }

    public CsvImportResponse(int importedCount, int skippedDuplicates, List<String> errors) {
        this.importedCount = importedCount;
        this.skippedDuplicates = skippedDuplicates;
        this.errors = errors;
    }

    public int getImportedCount() {
        return importedCount;
    }

    public void setImportedCount(int importedCount) {
        this.importedCount = importedCount;
    }

    public int getSkippedDuplicates() {
        return skippedDuplicates;
    }

    public void setSkippedDuplicates(int skippedDuplicates) {
        this.skippedDuplicates = skippedDuplicates;
    }

    public List<String> getErrors() {
        return errors;
    }

    public void setErrors(List<String> errors) {
        this.errors = errors;
    }
}
