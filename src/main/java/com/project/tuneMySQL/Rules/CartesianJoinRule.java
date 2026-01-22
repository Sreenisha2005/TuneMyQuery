package com.project.tuneMySQL.Rules;

import com.project.tuneMySQL.ai.enums.RiskLevel;
import com.project.tuneMySQL.dtos.OptimizationSuggestion;
import com.project.tuneMySQL.models.ParsedQuery;
import net.sf.jsqlparser.statement.select.PlainSelect;
import org.springframework.stereotype.Component;

@Component
public class CartesianJoinRule implements OptimizationRule {

    @Override
    public boolean isApplicable(ParsedQuery query) {
        PlainSelect ps = query.getPlainSelect();
        return ps.getJoins() != null &&
               ps.getJoins().stream().anyMatch(j -> j.getOnExpression() == null);
    }

    @Override
    public OptimizationSuggestion apply(ParsedQuery query) {
        return new OptimizationSuggestion(
            "CARTESIAN_JOIN",
            "JOIN without ON condition causes Cartesian product.",
                "",
                RiskLevel.CRITICAL
        );
    }


}
