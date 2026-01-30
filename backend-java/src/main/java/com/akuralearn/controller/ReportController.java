package com.akuralearn.controller;

import com.akuralearn.model.entity.WeeklySummary;
import com.akuralearn.service.WeeklySummaryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.UUID;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
@Tag(name = "Reports", description = "PDF report generation endpoints")
public class ReportController {

    private final WeeklySummaryService summaryService;

    @GetMapping("/download/summary/{studentId}")
    @Operation(summary = "Download weekly summary PDF")
    public ResponseEntity<ByteArrayResource> downloadSummary(
            @PathVariable UUID studentId,
            @RequestParam(required = false) String weekDate) {
        LocalDate date = weekDate != null ? LocalDate.parse(weekDate) : LocalDate.now();
        var summary = summaryService.getSummaryForWeek(studentId, date);

        // In a real implementation, we would use a PDF library like iText or Apache
        // PDFBox
        // to generate a PDF document based on the summary data.
        // For this placeholder, we'll return a simple text-based "PDF" to demonstrate
        // the endpoint.

        String pdfContent = generatePseudoPdfContent(summary);
        ByteArrayResource resource = new ByteArrayResource(pdfContent.getBytes());

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=weekly-summary-" + date + ".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .contentLength(resource.contentLength())
                .body(resource);
    }

    private String generatePseudoPdfContent(WeeklySummary summary) {
        return """
                BrightBud - Weekly Progress Report
                ===================================

                Student ID: %s
                Week: %s to %s

                Overview
                --------
                Total Sessions: %d
                Average Accuracy: %.2f%%
                Total Time Spent: %d minutes

                Key Insights
                ------------
                Strengths: %s
                Areas for Improvement: %s

                Recommendations:
                %s

                Generated on: %s
                """.formatted(
                summary.getStudent().getId(),
                summary.getWeekStartDate(),
                summary.getWeekEndDate(),
                summary.getTotalReadingSessions(),
                summary.getAverageAccuracy(),
                summary.getTotalTimeSpent(),
                summary.getStrengths(),
                summary.getAreasForImprovement(),
                summary.getRecommendations(),
                summary.getGeneratedAt());
    }
}
