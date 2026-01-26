package com.project.tuneMySQL.services;

import com.project.tuneMySQL.ai.RiskScorer;
import com.project.tuneMySQL.dtos.OptimizationSuggestion;
import com.project.tuneMySQL.dtos.OptimizationResponse;
import com.project.tuneMySQL.models.ParsedQuery;
import lombok.RequiredArgsConstructor;
import net.sf.jsqlparser.parser.CCJSqlParserUtil;
import net.sf.jsqlparser.statement.Statement;
import net.sf.jsqlparser.statement.select.Select;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
@RequiredArgsConstructor
public class SqlParserService {
    private final RiskScorer scorer;
    private final OptimizationEngine engine;

    public ParsedQuery parse(String sql) {

        try {
            Statement stmt = CCJSqlParserUtil.parse(sql);
//            Statement stmt = CCJSqlParserUtil.parse(
//                    "SELECT * FROM users WHERE active = 1"
//            );
            if (stmt == null) {
                throw new IllegalStateException("Parser returned null Statement");
            }

            if (!(stmt instanceof Select select)) {
                throw new IllegalArgumentException("Only SELECT queries are supported");
            }

            if (select.getPlainSelect() == null) {
                throw new UnsupportedOperationException(
                        "Only simple SELECT queries are supported (no UNION / subqueries yet)"
                );
            }


            return new ParsedQuery(select);

        } catch (Exception e) {
            throw new RuntimeException("Failed to parse SQL: " + sql, e);
        }
    }

    public OptimizationResponse queryAnalysis(String sql){
        ParsedQuery pq = parse(sql);
        List<OptimizationSuggestion> suggestions = engine.optimize(pq);
        String rating = scorer.riskAnalysis(pq, suggestions);
        OptimizationResponse optimizationResponse = OptimizationResponse.builder()
                .sql(sql)
                .rating(rating)
                .suggestions(suggestions)
                .build();

        return optimizationResponse;
    }

    //    public Statement sqlparse(String sql) {
//        try {
//            return (Statement) CCJSqlParserUtil.parse(sql);
//        } catch (Exception e) {
//            throw new InvalidSqlException("Invalid SQL syntax: " + e.getMessage());
//        }
//    }

}