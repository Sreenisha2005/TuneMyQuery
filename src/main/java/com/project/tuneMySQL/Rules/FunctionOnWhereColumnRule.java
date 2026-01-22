package com.project.tuneMySQL.Rules;

import com.project.tuneMySQL.ai.enums.RiskLevel;
import com.project.tuneMySQL.dtos.OptimizationSuggestion;
import com.project.tuneMySQL.models.ParsedQuery;
import net.sf.jsqlparser.expression.BinaryExpression;
import net.sf.jsqlparser.expression.Expression;
import net.sf.jsqlparser.expression.Function;
import org.springframework.stereotype.Component;

@Component
public class FunctionOnWhereColumnRule implements OptimizationRule {

    @Override
    public boolean isApplicable(ParsedQuery query) {
        Expression where = query.getPlainSelect().getWhere();
        return where != null && containsFunction(where);
    }

    private boolean containsFunction(Expression expr) {
        if (expr instanceof Function) return true;

        if (expr instanceof BinaryExpression bin) {
            return containsFunction(bin.getLeftExpression())
                || containsFunction(bin.getRightExpression());
        }
        return false;
    }

    @Override
    public OptimizationSuggestion apply(ParsedQuery query) {
        return new OptimizationSuggestion(
            "FUNCTION_ON_COLUMN",
            "Applying functions to columns in the WHERE clause prevents index usage.",
                "Rewrite the condition to avoid functions on indexed columns or store precomputed values.",
                RiskLevel.HIGH
        );
    }
}
