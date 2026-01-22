package com.project.tuneMySQL.Rules;

import com.project.tuneMySQL.ai.enums.RiskLevel;
import com.project.tuneMySQL.dtos.OptimizationSuggestion;
import com.project.tuneMySQL.models.ParsedQuery;
import net.sf.jsqlparser.statement.select.PlainSelect;
import org.springframework.stereotype.Component;

@Component
public class JoinWithoutWhere implements OptimizationRule{

    @Override
    public boolean isApplicable(ParsedQuery query) {
        PlainSelect ps = query.getPlainSelect();
        boolean hasJoin = ps.getJoins() != null && !ps.getJoins().isEmpty();
        boolean hasWhere = ps.getWhere() != null;
        boolean hasLimit = ps.getLimit() != null;
        boolean hasGroupBy = ps.getGroupBy() != null;

        return hasJoin && !hasWhere && !hasLimit && !hasGroupBy;
    }

    @Override
    public OptimizationSuggestion apply(ParsedQuery query) {
        return new OptimizationSuggestion(
                "JOIN_WITHOUT_WHERE",
                "JOIN without WHERE may produce large result sets.",
                "Add a WHERE clause or LIMIT to restrict rows if full join is not required.",
                RiskLevel.LOW
        );
    }
}