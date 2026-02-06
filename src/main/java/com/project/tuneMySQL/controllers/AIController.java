package com.project.tuneMySQL.controllers;

import com.project.tuneMySQL.dtos.AIOutput;
import com.project.tuneMySQL.dtos.OptimizationRequest;
import com.project.tuneMySQL.dtos.OptimizationResponse;
import com.project.tuneMySQL.services.AIService;
import com.project.tuneMySQL.services.SqlParserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class AIController {
    private final AIService aiService;
    private final SqlParserService parserService;

    @PostMapping("/input")
    public ResponseEntity<?> inputForLlm(@RequestBody OptimizationRequest request) {
        OptimizationResponse res = parserService.queryAnalysis(request.getSql());
        if (res == null){
            return ResponseEntity.badRequest().body("Something went wrong!");
        }

        return ResponseEntity.ok(aiService.inputForLlm(res));

    }

//    @PostMapping("/gemini")
//    public ResponseEntity<?> optimize(@RequestBody AIOutput input){
//        OptimizeResponse response = service.optimize(input);
//        if (response != null){
//            return ResponseEntity.ok(response);
//        }
//        return ResponseEntity.badRequest().body("Something went wrong!");
//    }
}
