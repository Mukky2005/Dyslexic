package com.akuralearn.controller;

import com.akuralearn.model.entity.WeeklySummary;
import com.akuralearn.service.WeeklySummaryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/summary")
@RequiredArgsConstructor
@Tag(name = "Weekly Summary", description = "Weekly progress reports for parents and teachers")
public class SummaryController {

    private final WeeklySummaryService summaryService;

    @GetMapping("/student/{studentId}")
    @Operation(summary = "Get all weekly summaries for student")
    public ResponseEntity<List<WeeklySummary>> getStudentSummaries(@PathVariable UUID studentId) {
        var summaries = summaryService.getStudentSummaries(studentId);
        return ResponseEntity.ok(summaries);
    }

    @GetMapping("/student/{studentId}/week")
    @Operation(summary = "Get summary for specific week")
    public ResponseEntity<WeeklySummary> getWeeklySummary(
            @PathVariable UUID studentId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate weekDate) {
        var summary = summaryService.getSummaryForWeek(studentId, weekDate);
        return ResponseEntity.ok(summary);
    }

    @PostMapping("/generate/{studentId}")
    @Operation(summary = "Generate weekly summary for student")
    public ResponseEntity<WeeklySummary> generateSummary(
            @PathVariable UUID studentId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate weekStartDate) {
        var summary = summaryService.generateWeeklySummary(studentId, weekStartDate);
        return ResponseEntity.ok(summary);
    }

    @GetMapping("/student/{studentId}/current")
    @Operation(summary = "Get current week summary")
    public ResponseEntity<WeeklySummary> getCurrentWeekSummary(@PathVariable UUID studentId) {
        var summary = summaryService.getSummaryForWeek(studentId, LocalDate.now());
        return ResponseEntity.ok(summary);
    }
}
