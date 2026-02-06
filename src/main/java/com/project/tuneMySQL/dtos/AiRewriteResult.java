package com.project.tuneMySQL.dtos;

import lombok.Data;

import java.util.List;

@Data
public class AiRewriteResult {
    private String optimizedQuery;
    private List<String> explanations;
}