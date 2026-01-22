package com.project.tuneMySQL.Rules;

import com.project.tuneMySQL.ai.enums.RiskLevel;
import com.project.tuneMySQL.dtos.OptimizationSuggestion;
import com.project.tuneMySQL.models.ParsedQuery;
import net.sf.jsqlparser.statement.select.PlainSelect;
import net.sf.jsqlparser.statement.select.SelectItem;
import org.springframework.stereotype.Component;

@Component
public class MissingGroupBy implements OptimizationRule{

    @Override
    public boolean isApplicable(ParsedQuery query) {
        PlainSelect select = query.getPlainSelect();
        boolean hasAggregate = select.getSelectItems().stream()
                .anyMatch(this::containsAggregate);

        boolean hasnonAggregate = select.getSelectItems().stream()
                .anyMatch(item -> !containsAggregate(item));

        boolean hasGroupBy = select.getGroupBy() != null;

        return hasAggregate && hasnonAggregate && !hasGroupBy;
    }

    @Override
    public OptimizationSuggestion apply(ParsedQuery query) {
        return new OptimizationSuggestion(
                "MISSING_GROUP_BY",
                "Query uses aggregate and non-aggregate columns without GROUP BY.",
                "Add a GROUP BY clause for all non-aggregated columns to ensure correct aggregation.",
                RiskLevel.HIGH
        );
    }

    private boolean containsAggregate(SelectItem item) {
        return item.toString().matches("(?i).*(COUNT|SUM|AVG|MIN|MAX)\\(.*");
    }
}
