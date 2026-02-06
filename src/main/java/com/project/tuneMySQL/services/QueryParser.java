package com.project.tuneMySQL.services;

import com.project.tuneMySQL.dtos.metadata.*;
import net.sf.jsqlparser.expression.Expression;
import net.sf.jsqlparser.expression.Function;
import net.sf.jsqlparser.expression.StringValue;
import net.sf.jsqlparser.expression.operators.conditional.AndExpression;
import net.sf.jsqlparser.expression.operators.conditional.OrExpression;
import net.sf.jsqlparser.expression.operators.relational.EqualsTo;
import net.sf.jsqlparser.expression.operators.relational.ExistsExpression;
import net.sf.jsqlparser.expression.operators.relational.InExpression;
import net.sf.jsqlparser.expression.operators.relational.LikeExpression;
import net.sf.jsqlparser.schema.Column;
import net.sf.jsqlparser.schema.Table;
import net.sf.jsqlparser.statement.select.*;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.stream.Collectors;

@Component
public class QueryParser {
    private static final Set<String> AGGREGATES =
            Set.of("COUNT(", "SUM(", "AVG(", "MIN(", "MAX(");

    public void extractSelect(PlainSelect ps, QueryMetadata metadata) {
        SelectMeta selectMeta = new SelectMeta();

        for (SelectItem<?> item : ps.getSelectItems()) {
            String value = item.toString();

            if ("*".equals(value)) {
                selectMeta.setSelectStar(true);

            } else if (value.endsWith(".*")) {
                selectMeta.getColumns().add(value);

            }
            Expression expr = item.getExpression();

            if (expr instanceof Column column) {
                selectMeta.getColumns().add(column.getFullyQualifiedName());

            } else if (expr instanceof Function function) {
                selectMeta.getAggregates().add(function.getName());

            } else {
                selectMeta.getExpressions().add(expr.toString());
            }
        }

        metadata.setSelectMeta(selectMeta);
    }

    public void extractFromAndJoins(PlainSelect ps, QueryMetadata metadata) {

        // ---------- FROM ----------
        FromItem from = ps.getFromItem();
        if (from instanceof Table table) {
            metadata.getTables().add(
                    new TableMeta(
                            table.getName(),
                            table.getAlias() != null ? table.getAlias().getName() : null
                    )
            );
        }
//        else {
//            // Optional: track derived tables / subselects
//
//        }

        // ---------- JOINS ----------
        if (ps.getJoins() == null) return;

        for (Join join : ps.getJoins()) {

            // Right-side table
            if (join.getRightItem() instanceof Table table) {
                metadata.getTables().add(
                        new TableMeta(
                                table.getName(),
                                table.getAlias() != null ? table.getAlias().getName() : null
                        )
                );
            }

            // Join condition(s)
            String onCondition = null;
            if (join.getOnExpressions() != null && !join.getOnExpressions().isEmpty()) {
                onCondition = join.getOnExpressions()
                        .stream()
                        .map(Expression::toString)
                        .collect(Collectors.joining(" AND "));
            }

            // Join type
            String joinType;
            if (join.isLeft()) {
                joinType = "LEFT";
            } else if (join.isRight()) {
                joinType = "RIGHT";
            } else if (join.isFull()) {
                joinType = "FULL";
            } else if (join.isCross()) {
                joinType = "CROSS";
            } else {
                joinType = "INNER";
            }

            metadata.getJoins().add(
                    new JoinMeta(joinType, onCondition)
            );
        }
    }

    public void extractWhere(PlainSelect ps, QueryMetadata metadata) {
        if (ps.getWhere() == null) return;
        walkExpression(ps.getWhere(), metadata);
    }

    public void walkExpression(Expression expr, QueryMetadata metadata) {

        if (expr == null) return;

        // ---------- LIKE ----------
        if (expr instanceof LikeExpression like) {

            boolean isLiteral =
                    like.getRightExpression() instanceof StringValue;

            metadata.getWhereConditions().add(
                    new WhereConditionMeta(
                            like.getLeftExpression().toString(),
                            "LIKE",
                            isLiteral ? "VALUE" : "EXPRESSION"
                    )
            );

            // recurse
            walkExpression(like.getLeftExpression(), metadata);
            walkExpression(like.getRightExpression(), metadata);

            // Leading wildcard check (SAFE)
            if (isLiteral) {
                StringValue sv = (StringValue) like.getRightExpression();
                String value = sv.getValue(); // no quotes
            }

            return;
        }

        // ---------- EQUALS ----------
        if (expr instanceof EqualsTo eq) {

            metadata.getWhereConditions().add(
                    new WhereConditionMeta(
                            eq.getLeftExpression().toString(),
                            "=",
                            "VALUE"
                    )
            );


            walkExpression(eq.getLeftExpression(), metadata);
            walkExpression(eq.getRightExpression(), metadata);

            return;
        }

        // ---------- IN ----------
        if (expr instanceof InExpression in) {

            boolean isSubquery =
                    in.getRightExpression() instanceof ParenthesedSelect;

            if (isSubquery) {
                extractSubquery((ParenthesedSelect) in.getRightExpression(), metadata);
            }

            metadata.getWhereConditions().add(
                    new WhereConditionMeta(
                            in.getLeftExpression().toString(),
                            "IN",
                            isSubquery ? "SUBQUERY" : "VALUE"
                    )
            );

            return;
        }

        // ---------- OR ----------
        if (expr instanceof OrExpression or) {

            walkExpression(or.getLeftExpression(), metadata);
            walkExpression(or.getRightExpression(), metadata);
            return;
        }

        // ---------- AND ----------
        if (expr instanceof AndExpression and) {
            walkExpression(and.getLeftExpression(), metadata);
            walkExpression(and.getRightExpression(), metadata);
            return;
        }

        // ---------- FUNCTIONS ----------
        if (expr instanceof Function function) {
            metadata.getFunctions().add(
                    new FunctionMeta(
                            function.getName(),
                            function.getParameters() != null
                                    ? function.getParameters().toString()
                                    : null,
                            "WHERE"
                    )
            );
            return;
        }

        // ---------- EXISTS ----------
        if (expr instanceof ExistsExpression exists) {
            if (exists.getRightExpression() instanceof ParenthesedSelect ps) {
                extractSubquery(ps, metadata);
            }
            return;
        }
    }


    public void extractSubquery(ParenthesedSelect ps, QueryMetadata metadata) {

        if (!(ps.getPlainSelect() instanceof PlainSelect subPs)) {
            return; // UNION etc — safe skip
        }

        boolean singleColumn = subPs.getSelectItems().size() == 1;
        boolean hasAggregation = subPs.getGroupBy() != null;

        String selectedColumn = null;
        if (singleColumn) {
            SelectItem<?> item = subPs.getSelectItems().getFirst();
            selectedColumn = item.toString();
        }

        String fromTable = subPs.getFromItem() != null
                ? subPs.getFromItem().toString()
                : null;

        SubqueryMeta meta = new SubqueryMeta(
                singleColumn,
                hasAggregation,
                selectedColumn,
                fromTable,
                false,  // correlation (future)
                true    // nullable risk (safe default)
        );

        metadata.getSubqueries().add(meta);
    }
}
