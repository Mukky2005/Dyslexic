package com.akuralearn.controller;

import com.akuralearn.model.entity.*;
import com.akuralearn.repository.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/students")
@RequiredArgsConstructor
@Tag(name = "Student Dashboard", description = "Student dashboard and learning activity endpoints")
@PreAuthorize("hasRole('STUDENT')")
public class StudentDashboardController {

    private final StudentProfileRepository studentProfileRepository;
    private final AssignedActivityRepository assignedActivityRepository;
    private final ProgressTrendRepository progressTrendRepository;
    private final AssessmentResultRepository assessmentResultRepository;

    @GetMapping("/dashboard")
    @Operation(summary = "Get student dashboard (minimal, encouraging)")
    public ResponseEntity<StudentDashboardResponse> getDashboard(@RequestParam UUID studentProfileId) {
        StudentProfile student = studentProfileRepository.findById(studentProfileId)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        // Get latest progress trend
        List<ProgressTrend> trends = progressTrendRepository
                .findByStudentOrderByWeekNumberDesc(student);
        ProgressTrend latestTrend = trends.isEmpty() ? null : trends.get(0);

        // Get pending activities
        List<AssignedActivity> pendingActivities = assignedActivityRepository
                .findByStudentAndStatus(student, AssignedActivity.ActivityStatus.NOT_STARTED);

        // Get in-progress activities
        List<AssignedActivity> inProgressActivities = assignedActivityRepository
                .findByStudentAndStatus(student, AssignedActivity.ActivityStatus.IN_PROGRESS);

        // Calculate badges/achievements
        int totalActivitiesCompleted = assignedActivityRepository
                .findByStudentAndStatus(student, AssignedActivity.ActivityStatus.COMPLETED)
                .size();

        List<Badge> badges = calculateBadges(student, totalActivitiesCompleted);

        // Get encouraging message based on status
        String encouragingMessage = getEncouragingMessage(latestTrend, student);

        StudentDashboardResponse response = new StudentDashboardResponse(
                student.getUser().getName(),
                student.getAge(),
                student.getLearningWeeks(),
                student.getConsecutiveLearningDays(),
                latestTrend != null ? latestTrend.getAiStatus().name() : "UNKNOWN",
                encouragingMessage,
                pendingActivities.size() + inProgressActivities.size(),
                totalActivitiesCompleted,
                badges,
                pendingActivities.stream()
                        .limit(5)
                        .map(this::mapToActivitySummary)
                        .collect(Collectors.toList()));

        return ResponseEntity.ok(response);
    }

    @GetMapping("/activities")
    @Operation(summary = "Get all assigned activities")
    public ResponseEntity<List<AssignedActivity>> getActivities(@RequestParam UUID studentProfileId) {
        StudentProfile student = studentProfileRepository.findById(studentProfileId)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        return ResponseEntity.ok(assignedActivityRepository.findByStudentOrderByAssignedDateDesc(student));
    }

    @GetMapping("/activities/{activityId}")
    @Operation(summary = "Get activity details")
    public ResponseEntity<AssignedActivity> getActivityDetail(@PathVariable UUID activityId) {
        AssignedActivity activity = assignedActivityRepository.findById(activityId)
                .orElseThrow(() -> new RuntimeException("Activity not found"));

        return ResponseEntity.ok(activity);
    }

    @PatchMapping("/activities/{activityId}/start")
    @Operation(summary = "Mark activity as started")
    public ResponseEntity<AssignedActivity> startActivity(@PathVariable UUID activityId) {
        AssignedActivity activity = assignedActivityRepository.findById(activityId)
                .orElseThrow(() -> new RuntimeException("Activity not found"));

        activity.setStatus(AssignedActivity.ActivityStatus.IN_PROGRESS);
        assignedActivityRepository.save(activity);

        return ResponseEntity.ok(activity);
    }

    @PatchMapping("/activities/{activityId}/complete")
    @Operation(summary = "Mark activity as completed")
    public ResponseEntity<AssignedActivity> completeActivity(@PathVariable UUID activityId) {
        AssignedActivity activity = assignedActivityRepository.findById(activityId)
                .orElseThrow(() -> new RuntimeException("Activity not found"));

        activity.setStatus(AssignedActivity.ActivityStatus.COMPLETED);
        activity.setCompletionDate(java.time.LocalDate.now());
        assignedActivityRepository.save(activity);

        return ResponseEntity.ok(activity);
    }

    @GetMapping("/badges")
    @Operation(summary = "Get student badges/achievements")
    public ResponseEntity<List<Badge>> getBadges(@RequestParam UUID studentProfileId) {
        StudentProfile student = studentProfileRepository.findById(studentProfileId)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        int totalActivitiesCompleted = assignedActivityRepository
                .findByStudentAndStatus(student, AssignedActivity.ActivityStatus.COMPLETED)
                .size();

        return ResponseEntity.ok(calculateBadges(student, totalActivitiesCompleted));
    }

    @GetMapping("/progress")
    @Operation(summary = "Get student progress overview")
    public ResponseEntity<StudentProgressResponse> getProgress(@RequestParam UUID studentProfileId) {
        StudentProfile student = studentProfileRepository.findById(studentProfileId)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        List<ProgressTrend> trends = progressTrendRepository
                .findByStudentOrderByWeekNumberDesc(student);

        List<AssessmentResult> results = assessmentResultRepository
                .findByStudentOrderByCreatedAtDesc(student);

        StudentProgressResponse response = new StudentProgressResponse(
                student.getLearningWeeks(),
                student.getConsecutiveLearningDays(),
                trends.stream().limit(8).collect(Collectors.toList()),
                results.stream().limit(3).collect(Collectors.toList()));

        return ResponseEntity.ok(response);
    }

    private List<Badge> calculateBadges(StudentProfile student, int completedActivities) {
        List<Badge> badges = new ArrayList<>();

        // Learning streak badges
        if (student.getConsecutiveLearningDays() >= 7) {
            badges.add(new Badge("🔥", "Week Warrior", "7 days learning streak!"));
        }
        if (student.getConsecutiveLearningDays() >= 30) {
            badges.add(new Badge("🏆", "Month Master", "30 days learning streak!"));
        }

        // Activity completion badges
        if (completedActivities >= 5) {
            badges.add(new Badge("⭐", "Rising Star", "Completed 5 activities"));
        }
        if (completedActivities >= 10) {
            badges.add(new Badge("🌟", "Shining Star", "Completed 10 activities"));
        }
        if (completedActivities >= 25) {
            badges.add(new Badge("💫", "Super Star", "Completed 25 activities"));
        }

        // Learning weeks badges
        if (student.getLearningWeeks() >= 4) {
            badges.add(new Badge("📚", "Book Lover", "4 weeks of learning"));
        }
        if (student.getLearningWeeks() >= 12) {
            badges.add(new Badge("🎓", "Scholar", "12 weeks of learning"));
        }

        return badges;
    }

    private String getEncouragingMessage(ProgressTrend latestTrend, StudentProfile student) {
        if (latestTrend == null) {
            return "Welcome! Start your learning journey today! 🌈";
        }

        return switch (latestTrend.getAiStatus()) {
            case GREEN -> "Amazing progress! Keep up the great work! 🌟";
            case YELLOW -> "You're doing well! Let's keep practicing! 💪";
            case RED -> "Every step counts! You've got this! 🚀";
        };
    }

    private ActivitySummary mapToActivitySummary(AssignedActivity activity) {
        return new ActivitySummary(
                activity.getId(),
                activity.getActivity().getName(),
                activity.getActivity().getObjective(),
                activity.getActivity().getDurationMinutes(),
                activity.getStatus().name(),
                activity.getAssignedDate());
    }

    // DTOs
    record StudentDashboardResponse(
            String studentName,
            Integer age,
            Integer learningWeeks,
            Integer consecutiveLearningDays,
            String currentStatus,
            String encouragingMessage,
            int pendingActivities,
            int completedActivities,
            List<Badge> badges,
            List<ActivitySummary> upcomingActivities) {
    }

    record Badge(
            String emoji,
            String name,
            String description) {
    }

    record ActivitySummary(
            UUID activityId,
            String name,
            String objective,
            Integer durationMinutes,
            String status,
            java.time.LocalDate assignedDate) {
    }

    record StudentProgressResponse(
            Integer learningWeeks,
            Integer consecutiveLearningDays,
            List<ProgressTrend> recentTrends,
            List<AssessmentResult> assessmentResults) {
    }
}
