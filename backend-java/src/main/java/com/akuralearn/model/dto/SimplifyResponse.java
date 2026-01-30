package com.akuralearn.model.dto;

public record SimplifyResponse(
        String original,
        String simplified,
        double readabilityScore,
        String method) {
}
