package com.project.tuneMySQL.Rules;

import com.project.tuneMySQL.ai.enums.RiskLevel;
import com.project.tuneMySQL.dtos.OptimizationSuggestion;

import com.project.tuneMySQL.models.ParsedQuery;
import net.sf.jsqlparser.expression.Expression;
import net.sf.jsqlparser.expression.operators.conditional.AndExpression;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;

@Component
public class RedundantConditionRule implements OptimizationRule {

    @Override
    public boolean isApplicable(ParsedQuery query) {
        Expression where = query.getPlainSelect().getWhere();
        if (where == null) return false;

        Set<String> conditions = new HashSet<>();
        return hasDuplicateConditions(where, conditions);
    }


    @Override
    public OptimizationSuggestion apply(ParsedQuery query) {
        return new OptimizationSuggestion(
                "REDUNDANT_CONDITION",
                "Duplicate conditions found in the WHERE clause.",
                "Remove redundant conditions to simplify the query and improve readability without affecting results.",
                RiskLevel.LOW
        );
    }

    private boolean hasDuplicateConditions(Expression expr, Set<String> seen) {
        if (expr instanceof AndExpression and) {
            return hasDuplicateConditions(and.getLeftExpression(), seen)
                    || hasDuplicateConditions(and.getRightExpression(), seen);
        }

        String normalized = expr.toString().toLowerCase();
        if (seen.contains(normalized)) return true;

        seen.add(normalized);
        return false;
    }
}

//public class RedundantConditionRule implements OptimizationRule {
//
//    @Override
//    public Optional<OptimizationSuggestion> analyze(Statement statement) {
//        String normalized = statement.toString().replaceAll("\\s+", "");
//        if (normalized.contains("1=1")) {
//            return Optional.of(
//                    new OptimizationSuggestion(
//                            "REDUNDANT_CONDITION",
//                            "Remove redundant conditions like 1=1 from WHERE clause."
//                    )
//            );
//        }
//        return Optional.empty();
//    }
//
//    @Override
//    public boolean rewrite(Statement statement) {
//
//        if (!(statement instanceof Select select)) return false;
//
//        PlainSelect body = (PlainSelect) select.getSelectBody();
//
//        if (body.getWhere() instanceof EqualsTo equals) {
//
//            if (equals.getLeftExpression() instanceof LongValue l1 &&
//                    equals.getRightExpression() instanceof LongValue l2 &&
//                    l1.getValue() == 1 && l2.getValue() == 1) {
//
//                body.setWhere(null);
//                return true;
//            }
//        }
//        return false;
//    }
//}