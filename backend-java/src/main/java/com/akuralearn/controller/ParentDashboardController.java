package com.akuralearn.controller;

import com.akuralearn.model.entity.*;
import com.akuralearn.service.FeedbackService;
import com.akuralearn.repository.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/parents")
@RequiredArgsConstructor
@Tag(name = "Parent Dashboard", description = "Parent dashboard and feedback endpoints")
@PreAuthorize("hasRole('PARENT')")
public class ParentDashboardController {

    private final FeedbackService feedbackService;
    private final ParentProfileRepository parentProfileRepository;
    private final ParentStudentLinkRepository parentStudentLinkRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final ProgressTrendRepository progressTrendRepository;
    private final AssignedActivityRepository assignedActivityRepository;

    @GetMapping("/dashboard")
    @Operation(summary = "Get parent dashboard overview")
    public ResponseEntity<ParentDashboardResponse> getDashboard(@RequestParam UUID parentProfileId) {
        ParentProfile parent = parentProfileRepository.findById(parentProfileId)
                .orElseThrow(() -> new RuntimeException("Parent not found"));

        // Get all linked students
        List<ParentStudentLink> links = parentStudentLinkRepository.findByParent(parent);

        List<StudentOverview> studentOverviews = links.stream()
                .map(link -> {
                    StudentProfile student = link.getStudent();

                    // Get latest progress trend
                    List<ProgressTrend> trends = progressTrendRepository
                            .findByStudentOrderByWeekNumberDesc(student);

                    ProgressTrend latestTrend = trends.isEmpty() ? null : trends.get(0);

                    // Get pending activities
                    List<AssignedActivity> pendingActivities = assignedActivityRepository
                            .findByStudentAndStatus(student, AssignedActivity.ActivityStatus.NOT_STARTED);

                    return new StudentOverview(
                            student.getId(),
                            student.getUser().getName(),
                            link.getNicknameForStudent(),
                            student.getAge(),
                            student.getDyslexiaLevel() != null ? student.getDyslexiaLevel().name() : "NOT_ASSESSED",
                            latestTrend != null ? latestTrend.getAiStatus().name() : "UNKNOWN",
                            latestTrend != null ? latestTrend.getWeekNumber() : null,
                            student.getLearningWeeks(),
                            student.getConsecutiveLearningDays(),
                            pendingActivities.size());
                })
                .collect(Collectors.toList());

        ParentDashboardResponse response = new ParentDashboardResponse(
                parent.getUser().getName(),
                parent.getParentRoleType().name(),
                studentOverviews);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/feedback")
    @Operation(summary = "Submit weekly feedback")
    public ResponseEntity<ParentFeedback> submitFeedback(
            @RequestParam UUID parentProfileId,
            @RequestParam UUID studentProfileId,
            @Valid @RequestBody FeedbackService.WeeklyFeedbackRequest request) {

        ParentFeedback feedback = feedbackService.submitWeeklyFeedback(
                studentProfileId,
                parentProfileId,
                request);

        return ResponseEntity.ok(feedback);
    }

    @GetMapping("/students/{studentId}/progress")
    @Operation(summary = "Get student progress trends")
    public ResponseEntity<List<ProgressTrend>> getStudentProgress(@PathVariable UUID studentId) {
        return ResponseEntity.ok(feedbackService.getStudentProgressTrends(studentId));
    }

    @GetMapping("/students/{studentId}/feedback-history")
    @Operation(summary = "Get feedback history for a student")
    public ResponseEntity<List<ParentFeedback>> getFeedbackHistory(@PathVariable UUID studentId) {
        return ResponseEntity.ok(feedbackService.getStudentFeedbackHistory(studentId));
    }

    @GetMapping("/students/{studentId}/activities")
    @Operation(summary = "Get assigned activities for a student")
    public ResponseEntity<List<AssignedActivity>> getAssignedActivities(@PathVariable UUID studentId) {
        StudentProfile student = studentProfileRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        return ResponseEntity.ok(assignedActivityRepository.findByStudentOrderByAssignedDateDesc(student));
    }

    // DTOs
    record ParentDashboardResponse(
            String parentName,
            String parentRole,
            List<StudentOverview> students) {
    }

    record StudentOverview(
            UUID studentId,
            String name,
            String nickname,
            Integer age,
            String dyslexiaLevel,
            String currentStatus,
            Integer currentWeek,
            Integer learningWeeks,
            Integer consecutiveLearningDays,
            int pendingActivities) {
    }
}
