package com.project.tuneMySQL.dtos.metadata;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SelectMeta {

    private boolean selectStar;
    private List<String> columns = new ArrayList<>();
    private List<String> aggregates = new ArrayList<>();
    private List<String> expressions = new ArrayList<>();
}