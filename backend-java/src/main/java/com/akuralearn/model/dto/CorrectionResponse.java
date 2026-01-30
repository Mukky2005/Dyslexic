package com.akuralearn.model.dto;

import java.util.List;

public record CorrectionResponse(
        String original,
        String corrected,
        List<String> suggestions,
        double confidence,
        String method) {
}
