package com.project.tuneMySQL.services;

import com.project.tuneMySQL.dtos.OptimizationSuggestion;
import com.project.tuneMySQL.models.ParsedQuery;
import com.project.tuneMySQL.Rules.OptimizationRule;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;


import javax.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OptimizationEngine {

    private final List<OptimizationRule> rules;

    public List<OptimizationSuggestion> optimize(ParsedQuery parsedQuery) {

        List<OptimizationSuggestion> suggestions = new ArrayList<>();

        for (OptimizationRule rule : rules) {
            if (rule.isApplicable(parsedQuery)) {
                System.out.println("Rule applied");
                suggestions.add(rule.apply(parsedQuery));
            }
        }
        return suggestions;
    }



    @PostConstruct
    public void init() {
        System.out.println("Loaded optimization rules: " + rules.size());
        rules.forEach(r -> System.out.println(r.getClass().getSimpleName()));
    }
}
