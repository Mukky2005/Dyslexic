package com.akuralearn.service;

import com.akuralearn.controller.AIController;
import com.akuralearn.model.dto.AnalysisResponse;
import com.akuralearn.model.dto.CorrectionResponse;
import com.akuralearn.model.dto.SimplifyResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AIService {

    @Value("${ai.service.url}")
    private String aiServiceUrl;

    private final WebClient.Builder webClientBuilder;

    public CorrectionResponse correctText(String text, String language) {
        try {
            var webClient = webClientBuilder.baseUrl(aiServiceUrl).build();

            var response = webClient.post()
                    .uri("/correct")
                    .bodyValue(Map.of("text", text, "language", language))
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();

            return new CorrectionResponse(
                    text,
                    (String) response.get("corrected"),
                    (List<String>) response.getOrDefault("suggestions", List.of()),
                    ((Number) response.getOrDefault("confidence", 0.0)).doubleValue(),
                    (String) response.getOrDefault("method", "fallback"));
        } catch (Exception e) {
            // Fallback if AI service is unavailable
            return new CorrectionResponse(text, text, List.of(), 0.0, "fallback");
        }
    }

    public AnalysisResponse analyzeErrors(List<AIController.ErrorInfo> errors) {
        try {
            var webClient = webClientBuilder.baseUrl(aiServiceUrl).build();

            var response = webClient.post()
                    .uri("/analyze")
                    .bodyValue(Map.of("errors", errors))
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();

            return new AnalysisResponse(
                    (Map<String, Integer>) response.getOrDefault("error_distribution", new HashMap<>()),
                    errors.size(),
                    (List<String>) response.getOrDefault("recommendations", List.of()),
                    (List<String>) response.getOrDefault("patterns", List.of()));
        } catch (Exception e) {
            return new AnalysisResponse(new HashMap<>(), errors.size(), List.of("Continue practicing"), List.of());
        }
    }

    public SimplifyResponse simplifyText(String text, String language) {
        try {
            var webClient = webClientBuilder.baseUrl(aiServiceUrl).build();

            var response = webClient.post()
                    .uri("/simplify")
                    .bodyValue(Map.of("text", text, "language", language))
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();

            return new SimplifyResponse(
                    text,
                    (String) response.getOrDefault("simplified", text),
                    ((Number) response.getOrDefault("readability_score", 0.0)).doubleValue(),
                    (String) response.getOrDefault("method", "fallback"));
        } catch (Exception e) {
            return new SimplifyResponse(text, text, 0.0, "fallback");
        }
    }

    public Map<String, String> generateAIReport(Map<String, Object> reportData) {
        try {
            var webClient = webClientBuilder.baseUrl(aiServiceUrl).build();

            var response = webClient.post()
                    .uri("/generate-report")
                    .bodyValue(reportData)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();

            Map<String, String> result = new HashMap<>();
            result.put("strengths", (String) response.getOrDefault("strengths", "Consulting AI..."));
            result.put("improvements", (String) response.getOrDefault("improvements", "Consulting AI..."));
            result.put("recommendations", (String) response.getOrDefault("recommendations", "Consulting AI..."));

            return result;
        } catch (Exception e) {
            Map<String, String> fallback = new HashMap<>();
            fallback.put("strengths", "Consistent engagement with learning modules.");
            fallback.put("improvements", "Phonetic matching and visual word recognition.");
            fallback.put("recommendations", "Continue daily 15-minute practice sessions.");
            return fallback;
        }
    }
}
