package com.project.tuneMySQL.dtos.metadata;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class JoinMeta {
    private String type; // INNER, LEFT, RIGHT
    private String onExpression;
}