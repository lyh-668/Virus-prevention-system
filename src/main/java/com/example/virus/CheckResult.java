package com.example.virus;

import java.time.LocalDateTime;
import java.util.List;

public class CheckResult {
    private String name;
    private String riskLevel;
    private int riskScore;
    private List<String> suggestions;
    private LocalDateTime checkedAt;

    public CheckResult(String name, String riskLevel, int riskScore, List<String> suggestions, LocalDateTime checkedAt) {
        this.name = name;
        this.riskLevel = riskLevel;
        this.riskScore = riskScore;
        this.suggestions = suggestions;
        this.checkedAt = checkedAt;
    }

    public String getName() {
        return name;
    }

    public String getRiskLevel() {
        return riskLevel;
    }

    public int getRiskScore() {
        return riskScore;
    }

    public List<String> getSuggestions() {
        return suggestions;
    }

    public LocalDateTime getCheckedAt() {
        return checkedAt;
    }
}
