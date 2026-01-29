package com.project.tuneMySQL.services;

import com.project.tuneMySQL.dtos.AiInput;
import com.project.tuneMySQL.dtos.OptimizationResponse;
import com.project.tuneMySQL.dtos.metadata.*;
import com.project.tuneMySQL.models.ParsedQuery;
import lombok.RequiredArgsConstructor;
import net.sf.jsqlparser.expression.BinaryExpression;
import net.sf.jsqlparser.expression.Expression;
import net.sf.jsqlparser.expression.ExpressionVisitorAdapter;
import net.sf.jsqlparser.expression.Function;
import net.sf.jsqlparser.expression.operators.conditional.AndExpression;
import net.sf.jsqlparser.expression.operators.conditional.OrExpression;
import net.sf.jsqlparser.expression.operators.relational.EqualsTo;
import net.sf.jsqlparser.expression.operators.relational.ExistsExpression;
import net.sf.jsqlparser.expression.operators.relational.InExpression;
import net.sf.jsqlparser.expression.operators.relational.LikeExpression;
import net.sf.jsqlparser.parser.ASTNodeAccessImpl;
import net.sf.jsqlparser.schema.Table;
import net.sf.jsqlparser.statement.select.*;
import net.sf.jsqlparser.util.deparser.ExpressionDeParser;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AIService {
    private final SqlParserService parserService;

    public AiInput inputForLlm(OptimizationResponse response){
        ParsedQuery pq = parserService.parse(response.getSql());
        PlainSelect ps = pq.getPlainSelect();

        QueryMetadata metadata = new QueryMetadata();
        metadata.setQueryType(QueryType.SELECT);

        extractSelect(ps, metadata);
        extractWhere(ps, metadata);
        extractFromAndJoins(ps, metadata);

//        System.out.println("WHERE RAW = " + ps.getWhere());
//        System.out.println("WHERE CLASS = " + ps.getWhere().getClass().getName());

        AiInput input = AiInput.builder()
                .originalSql(response.getSql())
                .parsedQuery(pq)
                .detectedIssues(response.getSuggestions())
                .queryMetadata(metadata)
                .build();

        return input;
    }

    private void extractSelect(PlainSelect ps, QueryMetadata metadata) {
        SelectMeta selectMeta = new SelectMeta();

        for (SelectItem<?> item : ps.getSelectItems()) {
            String value = item.toString();

            if ("*".equals(value)) {
                selectMeta.setSelectStar(true);

            } else if (value.endsWith(".*")) {
                selectMeta.getColumns().add(value);

            } else {
                selectMeta.getColumns().add(value);
            }
        }

        metadata.setSelectMeta(selectMeta);
    }

    private void extractFromAndJoins(PlainSelect ps, QueryMetadata metadata) {

        // ---------- FROM ----------
        FromItem from = ps.getFromItem();
        if (from instanceof Table table) {
            metadata.getTables().add(
                    new TableMeta(
                            table.getName(),
                            table.getAlias() != null ? table.getAlias().getName() : null
                    )
            );
        } else {
            // Optional: track derived tables / subselects
             metadata.getDetectedIssues().add("DERIVED_TABLE_IN_FROM");
        }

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

    private void extractWhere(PlainSelect ps, QueryMetadata metadata) {
        if (ps.getWhere() == null) return;
        walkExpression(ps.getWhere(), metadata);
    }

    private void walkExpression(Expression expr, QueryMetadata metadata) {

        if (expr == null) return;

        // ---------- LIKE ----------
        if (expr instanceof LikeExpression like) {

            metadata.getWhereConditions().add(
                    new WhereConditionMeta(
                            like.getLeftExpression().toString(),
                            "LIKE",
                            "VALUE"
                    )
            );

            String pattern = like.getRightExpression().toString();
            if (pattern.startsWith("'%") || pattern.startsWith("\"%")) {
                metadata.getDetectedIssues().add("LEADING_WILDCARD_LIKE");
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

            return;
        }

        // ---------- IN ----------
        if (expr instanceof InExpression in) {

            metadata.getWhereConditions().add(
                    new WhereConditionMeta(
                            in.getLeftExpression().toString(),
                            "IN",
                            "VALUE"
                    )
            );

            if (in.getRightExpression() instanceof ParenthesedSelect ps) {
                extractSubquery(ps, metadata);
            }

            return;
        }

        // ---------- OR ----------
        if (expr instanceof OrExpression or) {
            metadata.getDetectedIssues().add("OR_CONDITION");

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





    private void extractSubquery(Select ps, QueryMetadata metadata) {

        if (!(ps instanceof PlainSelect subPs)) {
            return; // UNION etc — skip for now
        }

        boolean singleColumn = subPs.getSelectItems().size() == 1;
        boolean hasAggregation = subPs.getGroupBy() != null;

        metadata.getSubqueries().add(
                new SubqueryMeta(singleColumn, hasAggregation)
        );
    }
}
