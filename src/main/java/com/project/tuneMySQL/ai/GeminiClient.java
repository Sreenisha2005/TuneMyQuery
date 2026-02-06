package com.project.tuneMySQL.ai;

import com.google.genai.Client;
import com.google.genai.types.GenerateContentResponse;
import com.project.tuneMySQL.dtos.AiPromptPayload;
import com.project.tuneMySQL.dtos.OptimizationSuggestion;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class GeminiClient {
    private final Client client;

    public GeminiClient(@Value("${gemini.key}") String apiKey) {

        if (apiKey == null || apiKey.isEmpty()) {
            throw new IllegalStateException("Gemini API key not configured");
        }

        this.client = Client.builder()
                .apiKey(apiKey)
                .build();
    }

    public String explainOptimization(AiPromptPayload payload) {
        StringBuilder builder = new StringBuilder();
        builder.append("Original SQL:");
        builder.append(payload.getOriginalQuery());
        builder.append("\n");
        builder.append("\n");
        builder.append("Global Constraints:");
        for (String constraints : payload.getHardConstraints()){
            builder.append("- ").append(constraints).append("\n");
        }

        builder.append("Detected Issues (Consider these issues mainly while rewriting optimized query): \n");
        for (OptimizationSuggestion suggestion : payload.getDetectedIssues()){
            builder.append("Rule: " + suggestion.getRule()+"\n");
            builder.append("Description: " + suggestion.getDescription()+"\n");
            builder.append("Recommendation: " + suggestion.getRecommendation()+"\n");
            builder.append("Rsik Level: " + suggestion.getRiskLevel()+"\n");
        }
        builder.append("Output format (JSON ONLY):\n");
        builder.append("{\n");
        builder.append("  \"optimizedQuery\": \"<string or null>\",\n");
        builder.append("  \"explanations\": [\"<string>\"]\n");
        builder.append("}\n");
        builder.append("Do not include markdown, comments, or extra text.\n");

        String prompt = builder.toString();

        System.out.println(prompt);

        try {

            String modelName = "gemini-3-pro-preview";
            GenerateContentResponse response = client.models.generateContent(
                    modelName,
                    prompt,
                    null
            );

            if (response != null && response.text() != null) {
                return response.text();
            } else {
                return "No explanation generated.";
            }

        } catch (Exception e) {
            return "AI explanation unavailable due to API error: " + e.getMessage();
        }
    }
}