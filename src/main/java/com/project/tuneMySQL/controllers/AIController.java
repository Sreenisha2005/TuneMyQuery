package com.project.tuneMySQL.controllers;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.project.tuneMySQL.dtos.AiInput;
import com.project.tuneMySQL.dtos.OptimizationRequest;
import com.project.tuneMySQL.dtos.OptimizationResponse;
import com.project.tuneMySQL.services.AIService;
import com.project.tuneMySQL.services.SqlParserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class AIController {
    private final AIService aiService;
    private final SqlParserService parserService;

    @PostMapping("/input")
    public AiInput inputForLlm(@RequestBody OptimizationRequest request) {
        OptimizationResponse res = parserService.queryAnalysis(request.getSql());
        if (res == null){
            return null;
        }

        return aiService.inputForLlm(res);

    }
}
