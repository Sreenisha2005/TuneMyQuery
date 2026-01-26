package com.project.tuneMySQL.dtos;

import com.project.tuneMySQL.dtos.metadata.QueryMetadata;
import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
@Builder
public class AiInput {
    private String originalsql;
    private List<OptimizationSuggestion> detectedissues;
    private QueryMetadata queryMetadata;
}
