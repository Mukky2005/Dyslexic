package com.akuralearn.model.dto;

import java.util.List;
import java.util.Map;

public record AnalysisResponse(
        Map<String, Integer> errorDistribution,
        int totalErrors,
        List<String> recommendations,
        List<String> patterns) {
}
