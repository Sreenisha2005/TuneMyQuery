package com.project.tuneMySQL.ai;

import com.project.tuneMySQL.ai.enums.RiskLevel;
import com.project.tuneMySQL.dtos.OptimizationSuggestion;
import com.project.tuneMySQL.models.ParsedQuery;
import org.springframework.stereotype.Component;

import java.util.List;

//done
@Component
public class RiskScorer {

    public static int getPenalty(RiskLevel severity) {
        return switch (severity) {
            case CRITICAL -> 40;
            case HIGH     -> 30;
            case MEDIUM   -> 15;
            case LOW      -> 5;
        };
    }

    public String riskAnalysis(ParsedQuery q, List<OptimizationSuggestion> suggestions){
        int score = 100;
        for (OptimizationSuggestion suggestion : suggestions){
            score -= getPenalty(suggestion.getRiskLevel());
        }

        score = Math.max(score, 0);
        return getRating(score);
    }

    public String getRating(int score) {
        if (score >= 90) return "EXCELLENT";
        if (score >= 75) return "GOOD";
        if (score >= 50) return "FAIR";
        return "POOR";
    }
}