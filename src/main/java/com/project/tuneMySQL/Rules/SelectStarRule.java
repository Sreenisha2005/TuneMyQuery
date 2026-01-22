package com.project.tuneMySQL.Rules;

import com.project.tuneMySQL.ai.enums.RiskLevel;
import com.project.tuneMySQL.dtos.OptimizationSuggestion;
import com.project.tuneMySQL.models.ParsedQuery;

import net.sf.jsqlparser.statement.select.SelectItem;
import org.springframework.stereotype.Component;

@Component
public class SelectStarRule implements OptimizationRule {

    @Override
    public boolean isApplicable(ParsedQuery query) {
        for (SelectItem<?> item : query.getPlainSelect().getSelectItems()) {
            String selectItem = item.toString().trim();

            if (selectItem.equals("*") || selectItem.endsWith(".*")) {
                return true;
            }
        }
        return false;
    }

    @Override
    public OptimizationSuggestion apply(ParsedQuery query) {
        return new OptimizationSuggestion(
                "SELECT_STAR",
                "Using SELECT * fetches unnecessary columns and increases I/O.",
                "Specify only the required columns to reduce data transfer and improve performance.",
                RiskLevel.MEDIUM
        );
    }
}