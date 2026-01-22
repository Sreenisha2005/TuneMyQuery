package com.project.tuneMySQL.ai;

import com.project.tuneMySQL.ai.enums.RiskLevel;
import com.project.tuneMySQL.models.ParsedQuery;
import org.springframework.stereotype.Component;

@Component
public class ExplanationGenerator {

    public String generate(ParsedQuery q, RiskLevel risk) {

        return switch (risk) {
            case HIGH ->
                    "This query is likely to cause performance issues due to full table scans, missing filters, or complex joins.";
            case MEDIUM ->
                    "This query may perform adequately on small datasets but could degrade as data volume grows.";
            default -> "This query is unlikely to cause performance issues under typical workloads.";
        };
    }
}