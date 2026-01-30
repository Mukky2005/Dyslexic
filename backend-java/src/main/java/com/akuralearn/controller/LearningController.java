package com.akuralearn.controller;

import com.akuralearn.model.entity.LearningSession;
import com.akuralearn.model.entity.ErrorTracking;
import com.akuralearn.repository.LearningSessionRepository;
import com.akuralearn.repository.ErrorTrackingRepository;
import com.akuralearn.repository.UserRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/learning")
@RequiredArgsConstructor
@Tag(name = "Learning", description = "Learning session and error tracking endpoints")
public class LearningController {

    private final LearningSessionRepository sessionRepository;
    private final ErrorTrackingRepository errorRepository;
    private final UserRepository userRepository;

    @PostMapping("/session/start")
    @Operation(summary = "Start a new learning session")
    public ResponseEntity<LearningSession> startSession(@RequestBody StartSessionRequest request) {
        var student = userRepository.findById(request.studentId())
                .orElseThrow(() -> new RuntimeException("Student not found"));

        var session = LearningSession.builder()
                .student(student)
                .moduleName(request.moduleName())
                .startedAt(LocalDateTime.now())
                .completionStatus("IN_PROGRESS")
                .createdAt(LocalDateTime.now())
                .build();

        return ResponseEntity.ok(sessionRepository.save(session));
    }

    @PostMapping("/session/end")
    @Operation(summary = "End a learning session")
    public ResponseEntity<LearningSession> endSession(@RequestBody EndSessionRequest request) {
        var session = sessionRepository.findById(request.sessionId())
                .orElseThrow(() -> new RuntimeException("Session not found"));

        session.setEndedAt(LocalDateTime.now());
        session.setCompletionStatus(request.status());
        session.setScore(request.score());
        session.setDurationMinutes(request.durationMinutes());

        return ResponseEntity.ok(sessionRepository.save(session));
    }

    @PostMapping("/error")
    @Operation(summary = "Log a learning error")
    public ResponseEntity<ErrorTracking> logError(@RequestBody LogErrorRequest request) {
        var student = userRepository.findById(request.studentId())
                .orElseThrow(() -> new RuntimeException("Student not found"));

        LearningSession session = null;
        if (request.sessionId() != null) {
            session = sessionRepository.findById(request.sessionId()).orElse(null);
        }

        var error = ErrorTracking.builder()
                .student(student)
                .session(session)
                .errorType(request.errorType())
                .context(request.context())
                .userInput(request.userInput())
                .expectedInput(request.expectedInput())
                .occurredAt(LocalDateTime.now())
                .build();

        return ResponseEntity.ok(errorRepository.save(error));
    }

    @GetMapping("/history/{studentId}")
    @Operation(summary = "Get learning session history")
    public ResponseEntity<List<LearningSession>> getHistory(@PathVariable UUID studentId) {
        return ResponseEntity.ok(sessionRepository.findByStudentIdOrderByStartedAtDesc(studentId));
    }

    // DTOs
    public record StartSessionRequest(UUID studentId, String moduleName) {
    }

    public record EndSessionRequest(UUID sessionId, String status, Integer score, Integer durationMinutes) {
    }

    public record LogErrorRequest(
            UUID studentId,
            UUID sessionId,
            String errorType,
            String context,
            String userInput,
            String expectedInput) {
    }
}
