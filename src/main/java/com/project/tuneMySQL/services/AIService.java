package com.project.tuneMySQL.services;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.project.tuneMySQL.ai.GeminiClient;
import com.project.tuneMySQL.dtos.AIOutput;
import com.project.tuneMySQL.dtos.AiPromptPayload;
import com.project.tuneMySQL.dtos.AiRewriteResult;
import com.project.tuneMySQL.dtos.OptimizationResponse;
import com.project.tuneMySQL.dtos.metadata.*;
import lombok.RequiredArgsConstructor;
import net.sf.jsqlparser.statement.select.*;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AIService {
    private final GeminiClient client;
    private final SqlParserService parserService;
    private final ObjectMapper mapper = new ObjectMapper();

    public AIOutput inputForLlm(OptimizationResponse response){
//        System.out.println("WHERE RAW = " + ps.getWhere());
//        System.out.println("WHERE CLASS = " + ps.getWhere().getClass().getName());
        AiPromptPayload payload = output(response);
        AiRewriteResult result = parse(client.explainOptimization(payload));
        AIOutput input = AIOutput.builder()
                .originalSql(response.getSql())
                .optimizedSql(result.getOptimizedQuery())
                .detectedIssues(response.getSuggestions())
                .explanations(result.getExplanations())
                .build();

        return input;
    }

    public AiRewriteResult parse(String llmOutput) {

        try {
            return mapper.readValue(llmOutput, AiRewriteResult.class);
        } catch (Exception e) {
            throw new IllegalStateException(
                    "Failed to parse LLM output as JSON",
                    e
            );
        }
    }

    public AiPromptPayload output(OptimizationResponse input) {

        List<String> globalConstraints = List.of(
                "do not change query results",
                "do not remove WHERE predicates",
                "do not invent tables or columns",
                "output valid SQL only"
        );

        return new AiPromptPayload(
                input.getSql(),
                globalConstraints,
                input.getSuggestions(),
                "Return JSON with optimizedQuery and explanations"
        );
    }
}
