package com.akuralearn.controller;

import com.akuralearn.model.entity.AssessmentQuestion;
import com.akuralearn.model.entity.AssessmentResult;
import com.akuralearn.model.entity.AssessmentSession;
import com.akuralearn.service.AssessmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/assessments")
@RequiredArgsConstructor
@Tag(name = "Assessments", description = "Dyslexia screening assessment endpoints")
public class AssessmentController {

    private final AssessmentService assessmentService;

    @PostMapping("/sessions/start")
    @PreAuthorize("hasAnyRole('STUDENT', 'TEACHER')")
    @Operation(summary = "Start a new assessment session")
    public ResponseEntity<AssessmentSession> startSession(@Valid @RequestBody StartSessionRequest request) {
        AssessmentSession session = assessmentService.startAssessmentSession(
                request.studentProfileId(),
                request.testNumber(),
                request.sessionNumber());
        return ResponseEntity.status(HttpStatus.CREATED).body(session);
    }

    @PostMapping("/sessions/{sessionId}/submit-answer")
    @PreAuthorize("hasAnyRole('STUDENT', 'TEACHER')")
    @Operation(summary = "Submit an answer for a question")
    public ResponseEntity<AssessmentQuestion> submitAnswer(
            @PathVariable UUID sessionId,
            @Valid @RequestBody AssessmentService.SubmitAnswerRequest request) {

        AssessmentQuestion question = assessmentService.submitAnswer(sessionId, request);
        return ResponseEntity.ok(question);
    }

    @GetMapping("/sessions/{sessionId}/questions")
    @PreAuthorize("hasAnyRole('STUDENT', 'TEACHER', 'PARENT')")
    @Operation(summary = "Get all questions for a session")
    public ResponseEntity<List<AssessmentQuestion>> getSessionQuestions(@PathVariable UUID sessionId) {
        return ResponseEntity.ok(assessmentService.getSessionQuestions(sessionId));
    }

    @PostMapping("/finalize")
    @PreAuthorize("hasAnyRole('STUDENT', 'TEACHER')")
    @Operation(summary = "Finalize assessment and calculate results")
    public ResponseEntity<AssessmentResult> finalizeAssessment(@Valid @RequestBody FinalizeRequest request) {
        AssessmentResult result = assessmentService.finalizeAssessment(
                request.studentProfileId(),
                request.isInitial());
        return ResponseEntity.ok(result);
    }

    @GetMapping("/students/{studentProfileId}/results")
    @PreAuthorize("hasAnyRole('STUDENT', 'TEACHER', 'PARENT')")
    @Operation(summary = "Get assessment results for a student")
    public ResponseEntity<List<AssessmentResult>> getStudentResults(@PathVariable UUID studentProfileId) {
        return ResponseEntity.ok(assessmentService.getStudentResults(studentProfileId));
    }

    @GetMapping("/students/{studentProfileId}/progress")
    @PreAuthorize("hasAnyRole('STUDENT', 'TEACHER', 'PARENT')")
    @Operation(summary = "Get student's assessment progress")
    public ResponseEntity<AssessmentService.AssessmentProgress> getAssessmentProgress(
            @PathVariable UUID studentProfileId) {
        return ResponseEntity.ok(assessmentService.getAssessmentProgress(studentProfileId));
    }

    // DTOs
    record StartSessionRequest(UUID studentProfileId, Integer testNumber, Integer sessionNumber) {
    }

    record FinalizeRequest(UUID studentProfileId, Boolean isInitial) {
    }
}
