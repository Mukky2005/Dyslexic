package com.akuralearn.controller;

import com.akuralearn.model.entity.ReadingPattern;
import com.akuralearn.service.ReadingService;
import com.akuralearn.service.ReadingService.ReadingAttemptResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/reading")
@RequiredArgsConstructor
@Tag(name = "Reading Practice", description = "Reading pattern and speech comparison endpoints")
public class ReadingController {

    private final ReadingService readingService;

    @GetMapping("/pattern/{studentId}")
    @Operation(summary = "Get next reading pattern for student")
    public ResponseEntity<ReadingPattern> getNextPattern(
            @PathVariable UUID studentId,
            @RequestParam(defaultValue = "BEGINNER") String difficultyLevel) {
        var pattern = readingService.getNextReadingPattern(studentId, difficultyLevel);
        return ResponseEntity.ok(pattern);
    }

    @PostMapping("/attempt")
    @Operation(summary = "Submit reading attempt with speech-to-text")
    public ResponseEntity<ReadingAttemptResult> submitAttempt(
            @RequestBody ReadingAttemptRequest request) {
        var result = readingService.processReadingAttempt(
                request.studentId(),
                request.patternId(),
                request.spokenText(),
                request.durationSeconds());
        return ResponseEntity.ok(result);
    }

    public record ReadingAttemptRequest(
            UUID studentId,
            UUID patternId,
            String spokenText,
            Integer durationSeconds) {
    }
}
