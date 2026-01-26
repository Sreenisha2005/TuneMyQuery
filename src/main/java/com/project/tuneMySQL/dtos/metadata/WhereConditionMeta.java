package com.project.tuneMySQL.dtos.metadata;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class WhereConditionMeta {
    private String left;
    private String operator;
    private String rightType;
}