package com.akuralearn.service;

import com.akuralearn.model.entity.*;
import com.akuralearn.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class WeeklySummaryService {

        private final WeeklySummaryRepository weeklySummaryRepository;
        private final ReadingAttemptRepository readingAttemptRepository;
        private final ReadingMistakeRepository readingMistakeRepository;
        private final UserRepository userRepository;
        private final AIService aiService;
        private final AssessmentResultRepository assessmentResultRepository;
        private final StudentProfileRepository studentProfileRepository;
        private final ErrorTrackingRepository errorTrackingRepository;
        private final AssessmentQuestionRepository assessmentQuestionRepository;
        private final AssessmentSessionRepository assessmentSessionRepository;

        /**
         * Generate weekly summary for a student
         */
        @Transactional
        public WeeklySummary generateWeeklySummary(UUID studentId, LocalDate weekStartDate) {
                var student = userRepository.findById(studentId)
                                .orElseThrow(() -> new RuntimeException("Student not found"));

                // Calculate week dates
                LocalDate weekStart = weekStartDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
                LocalDate weekEnd = weekStart.plusDays(6);

                // Check if summary already exists
                var existing = weeklySummaryRepository.findByStudentIdAndWeekStartDate(studentId, weekStart);
                if (existing.isPresent()) {
                        return existing.get();
                }

                // Get all reading attempts for the week
                LocalDateTime startDateTime = weekStart.atStartOfDay();
                LocalDateTime endDateTime = weekEnd.atTime(23, 59, 59);

                var attempts = readingAttemptRepository.findByStudentIdAndDateRange(
                                studentId, startDateTime, endDateTime);

                // Get all mistakes for the week
                var mistakes = readingMistakeRepository.findByStudentIdAndDateRange(
                                studentId, startDateTime, endDateTime);

                // Calculate statistics
                int totalSessions = attempts.size();
                int totalMistakes = mistakes.size();

                double averageAccuracy = attempts.stream()
                                .mapToDouble(a -> a.getAccuracyScore().doubleValue())
                                .average()
                                .orElse(0.0);

                int totalTimeSpent = attempts.stream()
                                .mapToInt(ReadingAttempt::getDurationSeconds)
                                .sum() / 60; // Convert to minutes

                int wordsRead = attempts.stream()
                                .mapToInt(a -> a.getReadingPattern().getWordCount())
                                .sum();

                // Mistake breakdown by type
                Map<String, Integer> mistakeBreakdown = mistakes.stream()
                                .collect(Collectors.groupingBy(
                                                ReadingMistake::getMistakeType,
                                                Collectors.summingInt(m -> 1)));

                // Common mistakes (top 5)
                Map<String, Object> commonMistakes = mistakes.stream()
                                .collect(Collectors.groupingBy(ReadingMistake::getExpectedWord))
                                .entrySet().stream()
                                .sorted((e1, e2) -> Integer.compare(e2.getValue().size(), e1.getValue().size()))
                                .limit(5)
                                .collect(Collectors.toMap(
                                                Map.Entry::getKey,
                                                e -> Map.of(
                                                                "count", e.getValue().size(),
                                                                "type", e.getValue().get(0).getMistakeType())));

                // Calculate improvement
                double improvementPercentage = calculateImprovement(studentId, weekStart);

                // Generate AI-powered insights using Ollama
                StudentProfile profile = studentProfileRepository.findByUserId(studentId).orElse(null);
                AssessmentResult latestResult = profile != null
                                ? assessmentResultRepository.findByStudentOrderByCreatedAtDesc(profile).stream()
                                                .findFirst()
                                                .orElse(null)
                                : null;

                // Fetch detailed errors from tracking
                var recentErrors = errorTrackingRepository.findByStudentIdOrderByOccurredAtDesc(studentId)
                                .stream().limit(10).map(e -> Map.of(
                                                "type", e.getErrorType(),
                                                "context", e.getContext(),
                                                "input", e.getUserInput(),
                                                "expected", e.getExpectedInput(),
                                                "time", e.getOccurredAt().toString()))
                                .collect(Collectors.toList());

                // Fetch screening mistakes
                var screeningMistakes = new ArrayList<>();
                if (profile != null) {
                        var sessions = assessmentSessionRepository.findByStudent(profile);
                        for (var sess : sessions) {
                                var questions = assessmentQuestionRepository
                                                .findByAssessmentSessionOrderByQuestionNumberAsc(sess);
                                for (var q : questions) {
                                        if (!q.getIsCorrect()) {
                                                screeningMistakes.add(Map.of(
                                                                "type",
                                                                q.getMistakes() != null ? q.getMistakes().getOrDefault(
                                                                                "type", "UNKNOWN") : "UNKNOWN",
                                                                "question", q.getQuestionText(),
                                                                "answer", q.getStudentAnswer(),
                                                                "correct", q.getCorrectAnswer()));
                                        }
                                }
                        }
                }

                Map<String, Object> aiInput = new HashMap<>();
                aiInput.put("student_name", student.getName());
                aiInput.put("screening_data", Map.of(
                                "dyslexiaLevel",
                                profile != null && profile.getDyslexiaLevel() != null
                                                ? profile.getDyslexiaLevel().name()
                                                : "PENDING",
                                "combinedScore", latestResult != null ? latestResult.getCombinedScore() : 0,
                                "mistakes", screeningMistakes));
                aiInput.put("performance_stats", Map.of(
                                "totalSessions", totalSessions,
                                "averageAccuracy", averageAccuracy,
                                "improvement", improvementPercentage));
                aiInput.put("mistakes", mistakeBreakdown);
                aiInput.put("recent_errors", recentErrors);

                Map<String, String> aiReport = aiService.generateAIReport(aiInput);

                String strengths = aiReport.get("strengths");
                String areasForImprovement = aiReport.get("improvements");
                String recommendations = aiReport.get("recommendations");

                // Create summary
                var summary = WeeklySummary.builder()
                                .student(student)
                                .weekStartDate(weekStart)
                                .weekEndDate(weekEnd)
                                .totalReadingSessions(totalSessions)
                                .totalMistakes(totalMistakes)
                                .averageAccuracy(averageAccuracy)
                                .totalTimeSpent(totalTimeSpent)
                                .wordsRead(wordsRead)
                                .mistakeBreakdown(mistakeBreakdown)
                                .commonMistakes(commonMistakes)
                                .improvementPercentage(improvementPercentage)
                                .strengths(strengths)
                                .areasForImprovement(areasForImprovement)
                                .recommendations(recommendations)
                                .build();

                return weeklySummaryRepository.save(summary);
        }

        private double calculateImprovement(UUID studentId, LocalDate currentWeekStart) {
                LocalDate previousWeekStart = currentWeekStart.minusWeeks(1);

                var previousSummary = weeklySummaryRepository.findByStudentIdAndWeekStartDate(
                                studentId, previousWeekStart);

                if (previousSummary.isEmpty()) {
                        return 0.0;
                }

                var currentAttempts = readingAttemptRepository.findByStudentIdAndDateRange(
                                studentId,
                                currentWeekStart.atStartOfDay(),
                                currentWeekStart.plusDays(6).atTime(23, 59, 59));

                if (currentAttempts.isEmpty()) {
                        return 0.0;
                }

                double currentAvg = currentAttempts.stream()
                                .mapToDouble(a -> a.getAccuracyScore().doubleValue())
                                .average()
                                .orElse(0.0);

                double previousAvg = previousSummary.get().getAverageAccuracy();

                return ((currentAvg - previousAvg) / previousAvg) * 100;
        }

        /**
         * Get all summaries for a student
         */
        public List<WeeklySummary> getStudentSummaries(UUID studentId) {
                return weeklySummaryRepository.findByStudentIdOrderByWeekStartDateDesc(studentId);
        }

        /**
         * Get summary for specific week
         */
        public WeeklySummary getSummaryForWeek(UUID studentId, LocalDate weekDate) {
                LocalDate weekStart = weekDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
                return weeklySummaryRepository.findByStudentIdAndWeekStartDate(studentId, weekStart)
                                .orElseGet(() -> generateWeeklySummary(studentId, weekStart));
        }
}
