package com.project.tuneMySQL.dtos.metadata;

import lombok.*;
import net.sf.jsqlparser.expression.StructType;

import java.util.ArrayList;
import java.util.List;


@AllArgsConstructor
@NoArgsConstructor
@Data
public class QueryMetadata {
    private QueryType queryType;

    private SelectMeta selectMeta = new SelectMeta();

    private List<TableMeta> tables = new ArrayList<>();
    private List<JoinMeta> joins = new ArrayList<>();
    private List<WhereConditionMeta> whereConditions = new ArrayList<>();
    private List<SubqueryMeta> subqueries = new ArrayList<>();
    private List<FunctionMeta> functions = new ArrayList<>();
    private List<String> detectedIssues = new ArrayList<>();

//    public void setSelectMeta(SelectMeta selectMeta) {
//        this.select = selectMeta;
//    }
}