package com.akuralearn.service;

import com.akuralearn.model.entity.*;
import com.akuralearn.repository.*;
import com.akuralearn.util.SimilarityScorer;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class AssessmentService {

        private final AssessmentSessionRepository assessmentSessionRepository;
        private final AssessmentQuestionRepository assessmentQuestionRepository;
        private final AssessmentResultRepository assessmentResultRepository;
        private final StudentProfileRepository studentProfileRepository;

        private static final double SIMILARITY_THRESHOLD = 0.8;
        private static final int QUESTIONS_PER_SESSION = 5; // 5 questions per session type
        private static final int TOTAL_SESSIONS = 8; // 8 session types

        /**
         * Start a new assessment session for a student
         */
        @Transactional
        public AssessmentSession startAssessmentSession(UUID studentProfileId, Integer testNumber,
                        Integer sessionNumber) {
                StudentProfile student = studentProfileRepository.findById(studentProfileId)
                                .orElseThrow(() -> new RuntimeException("Student not found"));

                // Validate test and session numbers
                if (testNumber < 1 || testNumber > 2) {
                        throw new RuntimeException("Test number must be 1 or 2");
                }
                if (sessionNumber < 1 || sessionNumber > TOTAL_SESSIONS) {
                        throw new RuntimeException("Session number must be between 1 and " + TOTAL_SESSIONS);
                }

                // Check if session already exists and is in progress
                Optional<AssessmentSession> existingSession = assessmentSessionRepository
                                .findByStudentAndTestNumberAndStatus(student, testNumber,
                                                AssessmentSession.SessionStatus.IN_PROGRESS);

                if (existingSession.isPresent()) {
                        return existingSession.get();
                }

                AssessmentSession session = AssessmentSession.builder()
                                .student(student)
                                .testNumber(testNumber)
                                .sessionNumber(sessionNumber)
                                .totalQuestions(QUESTIONS_PER_SESSION)
                                .questionsCompleted(0)
                                .status(AssessmentSession.SessionStatus.IN_PROGRESS)
                                .startedAt(LocalDateTime.now())
                                .build();

                return assessmentSessionRepository.save(session);
        }

        /**
         * Submit an answer for a question in an assessment session
         */
        @Transactional
        public AssessmentQuestion submitAnswer(UUID sessionId, SubmitAnswerRequest request) {
                AssessmentSession session = assessmentSessionRepository.findById(sessionId)
                                .orElseThrow(() -> new RuntimeException("Assessment session not found"));

                if (session.getStatus() == AssessmentSession.SessionStatus.COMPLETED) {
                        throw new RuntimeException("Session is already completed");
                }

                // Calculate similarity score
                double confidenceScore = SimilarityScorer.calculateSimilarity(
                                request.correctAnswer(),
                                request.studentAnswer());

                boolean isCorrect = confidenceScore >= SIMILARITY_THRESHOLD;

                // Categorize mistake if incorrect
                String mistakeType = null;
                if (!isCorrect) {
                        mistakeType = SimilarityScorer.categorizeMistake(
                                        request.correctAnswer(),
                                        request.studentAnswer(),
                                        confidenceScore);
                }

                AssessmentQuestion question = AssessmentQuestion.builder()
                                .assessmentSession(session)
                                .questionNumber(request.questionNumber())
                                .questionType(request.questionType())
                                .questionText(request.questionText())
                                .audioUrl(request.audioUrl())
                                .options(request.options())
                                .correctAnswer(request.correctAnswer())
                                .studentAnswer(request.studentAnswer())
                                .isCorrect(isCorrect)
                                .confidenceScore(BigDecimal.valueOf(confidenceScore).setScale(2, RoundingMode.HALF_UP))
                                .mistakes(mistakeType != null ? Map.of("type", mistakeType) : null)
                                .answeredAt(LocalDateTime.now())
                                .build();

                question = assessmentQuestionRepository.save(question);

                // Update session progress
                session.setQuestionsCompleted(session.getQuestionsCompleted() + 1);

                // Check if session is complete
                if (session.getQuestionsCompleted() >= session.getTotalQuestions()) {
                        session.setStatus(AssessmentSession.SessionStatus.COMPLETED);
                        session.setCompletedAt(LocalDateTime.now());
                }

                assessmentSessionRepository.save(session);

                return question;
        }

        /**
         * Get all questions for a session
         */
        public List<AssessmentQuestion> getSessionQuestions(UUID sessionId) {
                AssessmentSession session = assessmentSessionRepository.findById(sessionId)
                                .orElseThrow(() -> new RuntimeException("Assessment session not found"));

                return assessmentQuestionRepository.findByAssessmentSessionOrderByQuestionNumberAsc(session);
        }

        /**
         * Finalize assessment and calculate results
         */
        @Transactional
        public AssessmentResult finalizeAssessment(UUID studentProfileId, boolean isInitial) {
                StudentProfile student = studentProfileRepository.findById(studentProfileId)
                                .orElseThrow(() -> new RuntimeException("Student not found"));

                // Get all completed sessions for this student
                List<AssessmentSession> test1Sessions = assessmentSessionRepository
                                .findByStudentAndTestNumber(student, 1);
                List<AssessmentSession> test2Sessions = assessmentSessionRepository
                                .findByStudentAndTestNumber(student, 2);

                // Validate all sessions are completed
                long test1Completed = test1Sessions.stream()
                                .filter(s -> s.getStatus() == AssessmentSession.SessionStatus.COMPLETED)
                                .count();
                long test2Completed = test2Sessions.stream()
                                .filter(s -> s.getStatus() == AssessmentSession.SessionStatus.COMPLETED)
                                .count();

                if (test1Completed < TOTAL_SESSIONS || test2Completed < TOTAL_SESSIONS) {
                        throw new RuntimeException("Not all assessment sessions are completed");
                }

                // Calculate scores for each test
                BigDecimal test1Score = calculateTestScore(test1Sessions);
                BigDecimal test2Score = calculateTestScore(test2Sessions);

                // Combined score (average of both tests)
                BigDecimal combinedScore = test1Score.add(test2Score)
                                .divide(BigDecimal.valueOf(2), 2, RoundingMode.HALF_UP);

                // Determine dyslexia level based on combined score
                AssessmentResult.DyslexiaLevel dyslexiaLevel = classifyDyslexiaLevel(combinedScore);

                // Create assessment result
                AssessmentResult result = AssessmentResult.builder()
                                .student(student)
                                .test1Score(test1Score)
                                .test2Score(test2Score)
                                .combinedScore(combinedScore)
                                .dyslexiaLevel(dyslexiaLevel)
                                .isInitial(isInitial)
                                .createdAt(LocalDateTime.now())
                                .build();

                result = assessmentResultRepository.save(result);

                // Update student profile with dyslexia classification
                // Map AssessmentResult.DyslexiaLevel to StudentProfile.DyslexiaLevel if needed,
                // assuming they are compatible or same enum if defined in shared place.
                // Since they are defined separately, we need to map them or use one.
                // For now, mapping by name as they are identical.
                student.setDyslexiaLevel(StudentProfile.DyslexiaLevel.valueOf(dyslexiaLevel.name()));
                student.setDyslexiaSeverityScore(combinedScore);
                studentProfileRepository.save(student);

                return result;
        }

        /**
         * Calculate score for a single test (average of all session scores)
         */
        private BigDecimal calculateTestScore(List<AssessmentSession> sessions) {
                List<AssessmentQuestion> allQuestions = new ArrayList<>();

                for (AssessmentSession session : sessions) {
                        List<AssessmentQuestion> questions = assessmentQuestionRepository
                                        .findByAssessmentSession(session);
                        allQuestions.addAll(questions);
                }

                if (allQuestions.isEmpty()) {
                        return BigDecimal.ZERO;
                }

                // Calculate average confidence score
                double totalScore = allQuestions.stream()
                                .mapToDouble(q -> q.getConfidenceScore().doubleValue())
                                .average()
                                .orElse(0.0);

                return BigDecimal.valueOf(totalScore).setScale(2, RoundingMode.HALF_UP);
        }

        /**
         * Classify dyslexia level based on combined score
         * Score > 0.8 → NORMAL
         * Score 0.7-0.8 → LOW_LEVEL
         * Score 0.5-0.7 → MID_LEVEL
         * Score < 0.5 → HIGH_LEVEL
         */
        private AssessmentResult.DyslexiaLevel classifyDyslexiaLevel(BigDecimal score) {
                double scoreValue = score.doubleValue();

                if (scoreValue > 0.8) {
                        return AssessmentResult.DyslexiaLevel.NORMAL;
                } else if (scoreValue >= 0.7) {
                        return AssessmentResult.DyslexiaLevel.LOW_LEVEL;
                } else if (scoreValue >= 0.5) {
                        return AssessmentResult.DyslexiaLevel.MID_LEVEL;
                } else {
                        return AssessmentResult.DyslexiaLevel.HIGH_LEVEL;
                }
        }

        /**
         * Get assessment results for a student
         */
        public List<AssessmentResult> getStudentResults(UUID studentProfileId) {
                StudentProfile student = studentProfileRepository.findById(studentProfileId)
                                .orElseThrow(() -> new RuntimeException("Student not found"));

                return assessmentResultRepository.findByStudentOrderByCreatedAtDesc(student);
        }

        /**
         * Get student's current assessment progress
         */
        public AssessmentProgress getAssessmentProgress(UUID studentProfileId) {
                StudentProfile student = studentProfileRepository.findById(studentProfileId)
                                .orElseThrow(() -> new RuntimeException("Student not found"));

                List<AssessmentSession> allSessions = assessmentSessionRepository.findByStudent(student);

                long test1Completed = allSessions.stream()
                                .filter(s -> s.getTestNumber() == 1
                                                && s.getStatus() == AssessmentSession.SessionStatus.COMPLETED)
                                .count();

                long test2Completed = allSessions.stream()
                                .filter(s -> s.getTestNumber() == 2
                                                && s.getStatus() == AssessmentSession.SessionStatus.COMPLETED)
                                .count();

                return new AssessmentProgress(
                                (int) test1Completed,
                                (int) test2Completed,
                                TOTAL_SESSIONS,
                                test1Completed >= TOTAL_SESSIONS && test2Completed >= TOTAL_SESSIONS);
        }

        // DTOs
        public record SubmitAnswerRequest(
                        Integer questionNumber,
                        String questionType,
                        String questionText,
                        String audioUrl,
                        Map<String, Object> options,
                        String correctAnswer,
                        String studentAnswer) {
        }

        public record AssessmentProgress(
                        int test1CompletedSessions,
                        int test2CompletedSessions,
                        int totalSessionsPerTest,
                        boolean isComplete) {
        }
}
