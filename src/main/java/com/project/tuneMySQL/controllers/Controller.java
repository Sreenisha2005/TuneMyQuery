package com.project.tuneMySQL.controllers;

import com.project.tuneMySQL.dtos.OptimizationRequest;
import com.project.tuneMySQL.dtos.OptimizationResponse;
import com.project.tuneMySQL.services.OptimizationEngine;
import com.project.tuneMySQL.services.SqlParserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:5173")
public class Controller {
    private final SqlParserService parserService;


    @PostMapping("/optimize")
    public ResponseEntity<OptimizationResponse> optimize(@RequestBody OptimizationRequest request){
        System.out.println("Received SQL: " + request.getSql());
        return ResponseEntity.ok(parserService.queryAnalysis(request.getSql()));
    }
}
