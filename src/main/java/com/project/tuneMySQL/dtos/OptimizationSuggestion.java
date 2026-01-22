package com.project.tuneMySQL.dtos;

import com.project.tuneMySQL.ai.enums.RiskLevel;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class OptimizationSuggestion {
    private String rule;
    private String description;
    private String recommendation;
    private RiskLevel riskLevel;
}