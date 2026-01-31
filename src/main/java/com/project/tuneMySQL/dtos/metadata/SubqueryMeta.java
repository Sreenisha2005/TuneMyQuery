package com.project.tuneMySQL.dtos.metadata;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SubqueryMeta {
    private boolean singleColumn;
    private boolean hasAggregation;
    String selectedColumn;   // o.user_id
    String fromTable;        // orders
    boolean correlated;      // references outer query?
    boolean nullableRisk;

}