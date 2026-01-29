package com.project.tuneMySQL.dtos;

import com.project.tuneMySQL.dtos.metadata.QueryMetadata;
import com.project.tuneMySQL.models.ParsedQuery;
import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
@Builder
public class AiInput {
    private String originalSql;
    private ParsedQuery parsedQuery;
    private List<OptimizationSuggestion> detectedIssues;
    private QueryMetadata queryMetadata;
}
