package com.akuralearn.controller;

import com.akuralearn.model.entity.*;
import com.akuralearn.service.FeedbackService;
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
@RequestMapping("/api/v1/teachers")
@RequiredArgsConstructor
@Tag(name = "Teacher Dashboard", description = "Teacher dashboard and student management endpoints")
@PreAuthorize("hasRole('TEACHER')")
public class TeacherDashboardController {

    private final FeedbackService feedbackService;
    private final StudentProfileRepository studentProfileRepository;
    private final TeacherProfileRepository teacherProfileRepository;
    private final ProgressTrendRepository progressTrendRepository;
    private final AssessmentResultRepository assessmentResultRepository;

    @GetMapping("/dashboard")
    @Operation(summary = "Get teacher dashboard overview")
    public ResponseEntity<TeacherDashboardResponse> getDashboard(@RequestParam UUID teacherProfileId) {
        TeacherProfile teacher = teacherProfileRepository.findById(teacherProfileId)
                .orElseThrow(() -> new RuntimeException("Teacher not found"));

        // Get all students for this teacher
        List<StudentProfile> students = studentProfileRepository.findAll().stream()
                .filter(s -> s.getTeacher().getId().equals(teacherProfileId))
                .collect(Collectors.toList());

        // Get priority students (RED and YELLOW status)
        List<FeedbackService.StudentPriorityInfo> priorities = feedbackService
                .getStudentsByPriority(teacherProfileId);

        // Calculate statistics
        long totalStudents = students.size();
        long redStudents = priorities.stream()
                .filter(p -> p.aiStatus().equals("RED"))
                .count();
        long yellowStudents = priorities.stream()
                .filter(p -> p.aiStatus().equals("YELLOW"))
                .count();
        long greenStudents = priorities.stream()
                .filter(p -> p.aiStatus().equals("GREEN"))
                .count();

        TeacherDashboardResponse response = new TeacherDashboardResponse(
                teacher.getUser().getName(),
                teacher.getOrganization().getName(),
                (int) totalStudents,
                teacher.getMaxStudents(),
                (int) redStudents,
                (int) yellowStudents,
                (int) greenStudents,
                students.stream()
                        .map(this::mapToStudentSummary)
                        .collect(Collectors.toList()),
                priorities.stream()
                        .filter(p -> !p.aiStatus().equals("GREEN"))
                        .limit(10)
                        .collect(Collectors.toList()));

        return ResponseEntity.ok(response);
    }

    @GetMapping("/students/{studentId}")
    @Operation(summary = "Get detailed student information")
    public ResponseEntity<StudentDetailResponse> getStudentDetail(@PathVariable UUID studentId) {
        StudentProfile student = studentProfileRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        // Get latest progress trends
        List<ProgressTrend> trends = progressTrendRepository
                .findByStudentOrderByWeekNumberDesc(student);

        // Get assessment results
        List<AssessmentResult> results = assessmentResultRepository
                .findByStudentOrderByCreatedAtDesc(student);

        // Get parent feedback
        List<ParentFeedback> feedbacks = feedbackService.getStudentFeedbackHistory(studentId);

        StudentDetailResponse response = new StudentDetailResponse(
                student.getId(),
                student.getUser().getName(),
                student.getUser().getEmail(),
                student.getAge(),
                student.getStudentIdString(),
                student.getDyslexiaLevel() != null ? student.getDyslexiaLevel().name() : null,
                student.getDyslexiaSeverityScore() != null ? student.getDyslexiaSeverityScore().doubleValue() : null,
                student.getLearningWeeks(),
                student.getConsecutiveLearningDays(),
                trends.stream().limit(8).collect(Collectors.toList()),
                results.stream().limit(5).collect(Collectors.toList()),
                feedbacks.stream().limit(8).collect(Collectors.toList()));

        return ResponseEntity.ok(response);
    }

    @GetMapping("/priorities")
    @Operation(summary = "Get priority students list")
    public ResponseEntity<List<FeedbackService.StudentPriorityInfo>> getPriorityStudents(
            @RequestParam UUID teacherProfileId) {
        return ResponseEntity.ok(feedbackService.getStudentsByPriority(teacherProfileId));
    }

    @PostMapping("/students/{studentId}/notes")
    @Operation(summary = "Add teacher note/intervention")
    public ResponseEntity<TeacherNote> addNote(
            @PathVariable UUID studentId,
            @RequestParam UUID teacherProfileId,
            @RequestBody AddNoteRequest request) {

        TeacherNote note = feedbackService.addTeacherNote(
                studentId,
                teacherProfileId,
                request.weekNumber(),
                request.interventionType(),
                request.notes());

        return ResponseEntity.ok(note);
    }

    private StudentSummary mapToStudentSummary(StudentProfile student) {
        // Get latest progress trend
        List<ProgressTrend> trends = progressTrendRepository
                .findByStudentOrderByWeekNumberDesc(student);

        String latestStatus = trends.isEmpty() ? "UNKNOWN" : trends.get(0).getAiStatus().name();

        return new StudentSummary(
                student.getId(),
                student.getUser().getName(),
                student.getAge(),
                student.getDyslexiaLevel() != null ? student.getDyslexiaLevel().name() : "NOT_ASSESSED",
                latestStatus,
                student.getLearningWeeks());
    }

    // DTOs
    record TeacherDashboardResponse(
            String teacherName,
            String organizationName,
            int totalStudents,
            int maxStudents,
            int redStudents,
            int yellowStudents,
            int greenStudents,
            List<StudentSummary> allStudents,
            List<FeedbackService.StudentPriorityInfo> priorityStudents) {
    }

    record StudentSummary(
            UUID studentId,
            String name,
            Integer age,
            String dyslexiaLevel,
            String latestStatus,
            Integer learningWeeks) {
    }

    record StudentDetailResponse(
            UUID studentId,
            String name,
            String email,
            Integer age,
            String studentIdString,
            String dyslexiaLevel,
            Double dyslexiaSeverityScore,
            Integer learningWeeks,
            Integer consecutiveLearningDays,
            List<ProgressTrend> recentTrends,
            List<AssessmentResult> assessmentResults,
            List<ParentFeedback> parentFeedbacks) {
    }

    record AddNoteRequest(
            Integer weekNumber,
            String interventionType,
            String notes) {
    }
}
