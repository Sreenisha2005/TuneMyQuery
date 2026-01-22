package com.project.tuneMySQL.dtos;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class OptimizationResponse {
    private String sql;
    private List<OptimizationSuggestion> suggestions;
    private String rating;
}
