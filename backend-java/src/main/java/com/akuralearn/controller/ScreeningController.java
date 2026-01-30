package com.akuralearn.controller;

import com.akuralearn.model.entity.ScreeningAssessment;
import com.akuralearn.repository.ScreeningAssessmentRepository;
import com.akuralearn.repository.UserRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/screening")
@RequiredArgsConstructor
@Tag(name = "Screening", description = "Dyslexia screening assessment endpoints")
public class ScreeningController {

        private final ScreeningAssessmentRepository screeningRepository;
        private final UserRepository userRepository;

        @PostMapping("/submit")
        @Operation(summary = "Submit screening assessment")
        public ResponseEntity<SubmitResponse> submitAssessment(@RequestBody SubmitRequest request) {
                var student = userRepository.findById(request.studentId())
                                .orElseThrow(() -> new RuntimeException("Student not found"));

                var assessment = ScreeningAssessment.builder()
                                .student(student)
                                .phoneticIndicator(request.indicators().phonetic())
                                .visualIndicator(request.indicators().visual())
                                .memoryIndicator(request.indicators().memory())
                                .fluencyIndicator(request.indicators().fluency())
                                .riskLevel(request.riskLevel())
                                .recommendedTrack(request.recommendedTrack())
                                .responses(request.responses())
                                .totalDuration(calculateDuration(request.responses()))
                                .completed(true)
                                .completedAt(LocalDateTime.now())
                                .assessmentDate(LocalDateTime.now())
                                .createdAt(LocalDateTime.now())
                                .build();

                assessment = screeningRepository.save(assessment);

                return ResponseEntity.ok(new SubmitResponse(
                                "Assessment submitted successfully",
                                new AssessmentInfo(
                                                assessment.getId(),
                                                assessment.getAssessmentDate(),
                                                assessment.getRiskLevel(),
                                                assessment.getRecommendedTrack())));
        }

        @GetMapping("/results/{studentId}")
        @Operation(summary = "Get latest screening results")
        public ResponseEntity<ScreeningAssessment> getResults(@PathVariable UUID studentId) {
                var assessment = screeningRepository.findFirstByStudentIdOrderByAssessmentDateDesc(studentId)
                                .orElseThrow(() -> new RuntimeException("No assessment found"));
                return ResponseEntity.ok(assessment);
        }

        @GetMapping("/history/{studentId}")
        @Operation(summary = "Get assessment history")
        public ResponseEntity<List<ScreeningAssessment>> getHistory(@PathVariable UUID studentId) {
                var assessments = screeningRepository.findByStudentIdOrderByAssessmentDateDesc(studentId);
                return ResponseEntity.ok(assessments);
        }

        private Integer calculateDuration(Map<String, Object> responses) {
                // Calculate total duration from responses
                return 900; // Default 15 minutes
        }

        record SubmitRequest(
                        UUID studentId,
                        Map<String, Object> responses,
                        Indicators indicators,
                        String riskLevel,
                        String recommendedTrack,
                        Map<String, String> transcripts) {
        }

        record Indicators(
                        BigDecimal phonetic,
                        BigDecimal visual,
                        BigDecimal memory,
                        BigDecimal fluency,
                        BigDecimal speechAccuracy) {
        }

        record SubmitResponse(String message, AssessmentInfo assessment) {
        }

        record AssessmentInfo(
                        UUID id,
                        LocalDateTime assessmentDate,
                        String riskLevel,
                        String recommendedTrack) {
        }
}
