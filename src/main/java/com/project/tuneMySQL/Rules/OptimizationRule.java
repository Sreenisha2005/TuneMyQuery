package com.project.tuneMySQL.Rules;

import com.project.tuneMySQL.dtos.OptimizationSuggestion;

import com.project.tuneMySQL.models.ParsedQuery;

public interface OptimizationRule {
//    Optional<OptimizationSuggestion> analyze(Statement stmt);
//    boolean rewrite(Statement stmt);
    boolean isApplicable(ParsedQuery query);

    OptimizationSuggestion apply(ParsedQuery query);
}