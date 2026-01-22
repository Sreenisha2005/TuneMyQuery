package com.project.tuneMySQL.Rules;

import com.project.tuneMySQL.ai.enums.RiskLevel;
import com.project.tuneMySQL.dtos.OptimizationSuggestion;
import com.project.tuneMySQL.models.ParsedQuery;
import net.sf.jsqlparser.statement.select.PlainSelect;
import org.springframework.stereotype.Component;

@Component
public class OrderByWithoutLimitRule implements OptimizationRule{

    @Override
    public boolean isApplicable(ParsedQuery query) {
        PlainSelect ps = query.getPlainSelect();
        return ps.getOrderByElements() != null && ps.getLimit() != null;
    }

    @Override
    public OptimizationSuggestion apply(ParsedQuery query) {
        return new OptimizationSuggestion(
                "ORDER_BY_WITHOUT_LIMIT",
                "ORDER BY without LIMIT may cause full sorting of large result sets.",
                "Consider adding a LIMIT clause or indexing the ORDER BY columns to reduce sorting cost.",
                RiskLevel.LOW
        );
    }
}
