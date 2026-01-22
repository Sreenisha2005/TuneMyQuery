package com.project.tuneMySQL.Rules;

import com.project.tuneMySQL.ai.enums.RiskLevel;
import com.project.tuneMySQL.dtos.OptimizationSuggestion;
import com.project.tuneMySQL.models.ParsedQuery;
import net.sf.jsqlparser.statement.select.PlainSelect;
import org.springframework.stereotype.Component;

@Component
public class UnnecessaryDistinct implements OptimizationRule{

    @Override
    public boolean isApplicable(ParsedQuery query) {
        PlainSelect select = query.getPlainSelect();
        return select.getDistinct() != null && select.getJoins() == null
                && select.getJoins().isEmpty() && select.getGroupBy() == null;
    }

    @Override
    public OptimizationSuggestion apply(ParsedQuery query) {
        return new OptimizationSuggestion(
                "UNNECESSARY_DISTINCT",
                "DISTINCT may cause unnecessary sorting or hashing operations.",
                "Remove DISTINCT if the selected column is already unique or duplicates are acceptable.",
                RiskLevel.MEDIUM
        );
    }
}