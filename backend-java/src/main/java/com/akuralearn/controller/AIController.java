package com.akuralearn.controller;

import com.akuralearn.model.dto.AIRequest;
import com.akuralearn.model.dto.AnalysisResponse;
import com.akuralearn.model.dto.CorrectionResponse;
import com.akuralearn.model.dto.SimplifyResponse;
import com.akuralearn.service.AIService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
@Tag(name = "AI Services", description = "AI-powered text correction and analysis")
public class AIController {

    private final AIService aiService;

    @PostMapping("/correct-text")
    @Operation(summary = "Correct Tamil text using AI")
    public ResponseEntity<CorrectionResponse> correctText(@RequestBody TextRequest request) {
        var result = aiService.correctText(request.text(), request.language());
        return ResponseEntity.ok(result);
    }

    @PostMapping("/analyze-errors")
    @Operation(summary = "Analyze error patterns")
    public ResponseEntity<AnalysisResponse> analyzeErrors(@RequestBody ErrorsRequest request) {
        var result = aiService.analyzeErrors(request.errors());
        return ResponseEntity.ok(result);
    }

    @PostMapping("/simplify")
    @Operation(summary = "Simplify text for easier reading")
    public ResponseEntity<SimplifyResponse> simplifyText(@RequestBody TextRequest request) {
        var result = aiService.simplifyText(request.text(), request.language());
        return ResponseEntity.ok(result);
    }

    // Request DTOs
    public record TextRequest(String text, String language) {
    }

    public record ErrorsRequest(List<ErrorInfo> errors) {
    }

    public record ErrorInfo(String type, String word) {
    }
}
