package com.akuralearn.controller;

import com.akuralearn.model.entity.LearningSession;
import com.akuralearn.model.entity.WeeklySummary;
import com.akuralearn.repository.LearningSessionRepository;
import com.akuralearn.repository.WeeklySummaryRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/progress")
@RequiredArgsConstructor
@Tag(name = "Progress", description = "Progress tracking and analytics endpoints")
public class ProgressController {

    private final WeeklySummaryRepository summaryRepository;
    private final LearningSessionRepository sessionRepository;

    @GetMapping("/overview/{studentId}")
    @Operation(summary = "Get student progress overview")
    public ResponseEntity<ProgressOverview> getProgressOverview(@PathVariable UUID studentId) {
        var sessions = sessionRepository.findByStudentIdOrderByStartedAtDesc(studentId);

        int totalSessions = sessions.size();
        int completedSessions = (int) sessions.stream()
                .filter(s -> "COMPLETED".equals(s.getCompletionStatus()))
                .count();

        int totalTime = sessions.stream()
                .mapToInt(s -> s.getDurationMinutes() != null ? s.getDurationMinutes() : 0)
                .sum();

        double avgScore = sessions.stream()
                .filter(s -> s.getScore() != null)
                .mapToInt(LearningSession::getScore)
                .average()
                .orElse(0.0);

        return ResponseEntity.ok(new ProgressOverview(
                totalSessions,
                completedSessions,
                totalTime,
                avgScore));
    }

    @GetMapping("/teacher/{teacherId}")
    @Operation(summary = "Get teacher dashboard metrics")
    public ResponseEntity<Map<String, Object>> getTeacherMetrics(@PathVariable UUID teacherId) {
        // Mock data for teacher dashboard - in real app, would query teacher's students
        Map<String, Object> metrics = new HashMap<>();
        metrics.put("totalStudents", 25);
        metrics.put("activeStudents", 18);
        metrics.put("atRiskStudents", 3);
        metrics.put("avgClassProgress", 72.5);
        return ResponseEntity.ok(metrics);
    }

    public record ProgressOverview(
            int totalSessions,
            int completedSessions,
            int totalTimeMinutes,
            double averageScore) {
    }
}
