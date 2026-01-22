package com.project.tuneMySQL.Rules;

import com.project.tuneMySQL.ai.enums.RiskLevel;
import com.project.tuneMySQL.dtos.OptimizationSuggestion;
import com.project.tuneMySQL.models.ParsedQuery;
import net.sf.jsqlparser.statement.select.PlainSelect;
import org.springframework.stereotype.Component;

@Component
public class LeadingWildcardLike implements OptimizationRule {

    @Override
    public boolean isApplicable(ParsedQuery query) {
        PlainSelect ps = query.getPlainSelect();

        if (ps.getWhere() == null) {
            return false;
        }

        return ps.getWhere().toString().matches("(?i).*LIKE\\s+'%.*'");
    }

    @Override
    public OptimizationSuggestion apply(ParsedQuery query) {
        return new OptimizationSuggestion(
                "LEADING_WILDCARD_LIKE",
                "Leading wildcard LIKE disables index usage and causes full table scans.",
                "Use prefix searches (e.g., 'abc%') or consider FULLTEXT indexing for substring search.",
                RiskLevel.HIGH
        );
    }
}
