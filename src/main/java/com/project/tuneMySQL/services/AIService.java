package com.project.tuneMySQL.services;

import com.project.tuneMySQL.dtos.AiInput;
import com.project.tuneMySQL.dtos.OptimizationResponse;
import com.project.tuneMySQL.dtos.metadata.*;
import com.project.tuneMySQL.models.ParsedQuery;
import lombok.RequiredArgsConstructor;
import net.sf.jsqlparser.expression.Expression;
import net.sf.jsqlparser.expression.Function;
import net.sf.jsqlparser.expression.operators.conditional.AndExpression;
import net.sf.jsqlparser.expression.operators.conditional.OrExpression;
import net.sf.jsqlparser.expression.operators.relational.EqualsTo;
import net.sf.jsqlparser.expression.operators.relational.ExistsExpression;
import net.sf.jsqlparser.expression.operators.relational.InExpression;
import net.sf.jsqlparser.expression.operators.relational.LikeExpression;
import net.sf.jsqlparser.schema.Table;
import net.sf.jsqlparser.statement.select.*;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AIService {
    private final QueryParser queryParser;
    private final SqlParserService parserService;

    public AiInput inputForLlm(OptimizationResponse response){
        ParsedQuery pq = parserService.parse(response.getSql());
        PlainSelect ps = pq.getPlainSelect();

        QueryMetadata metadata = new QueryMetadata();
        metadata.setQueryType(QueryType.SELECT);

        queryParser.extractSelect(ps, metadata);
        queryParser.extractWhere(ps, metadata);
        queryParser.extractFromAndJoins(ps, metadata);

//        System.out.println("WHERE RAW = " + ps.getWhere());
//        System.out.println("WHERE CLASS = " + ps.getWhere().getClass().getName());

        AiInput input = AiInput.builder()
                .originalSql(response.getSql())
                .detectedIssues(response.getSuggestions())
                .queryMetadata(metadata)
                .build();

        return input;
    }
}
