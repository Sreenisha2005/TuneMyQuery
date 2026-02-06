package com.project.tuneMySQL.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class AiPromptPayload {
    private String originalQuery;
    private List<String> hardConstraints;
    private List<OptimizationSuggestion> detectedIssues;
    private String outputFormat;
}