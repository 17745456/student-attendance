package com.example.attendance.dto;

import java.util.ArrayList;
import java.util.List;

public class ImportResult {
    private int successCount = 0;
    private int failCount = 0;
    private int totalCount = 0;
    private List<String> errors = new ArrayList<>();

    public void incrementSuccess() {
        this.successCount++;
        this.totalCount++;
    }

    public void incrementFail() {
        this.failCount++;
        this.totalCount++;
    }

    public void addError(String error) {
        this.errors.add(error);
    }

    public int getSuccessCount() {
        return successCount;
    }

    public int getFailCount() {
        return failCount;
    }

    public int getTotalCount() {
        return totalCount;
    }

    public List<String> getErrors() {
        return errors;
    }
}
