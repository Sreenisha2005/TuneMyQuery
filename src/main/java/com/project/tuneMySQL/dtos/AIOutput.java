package com.project.tuneMySQL.dtos;

import com.project.tuneMySQL.dtos.metadata.QueryMetadata;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class AIOutput {
    private String originalSql;
    private String optimizedSql;
    private List<OptimizationSuggestion> detectedIssues;
    private List<String> explanations;
}
