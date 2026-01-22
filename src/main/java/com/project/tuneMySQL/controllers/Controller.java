package com.project.tuneMySQL.controllers;

import com.project.tuneMySQL.dtos.OptimizationRequest;
import com.project.tuneMySQL.dtos.OptimizationResponse;
import com.project.tuneMySQL.services.OptimizationEngine;
import com.project.tuneMySQL.services.SqlParserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class Controller {
    private final SqlParserService parserService;
    private final OptimizationEngine engine;

    @GetMapping("/optimize")
    public ResponseEntity<OptimizationResponse> optimize(@RequestBody OptimizationRequest request){
        return ResponseEntity.ok(parserService.queryAnalysis(request.getSql()));
    }
}
