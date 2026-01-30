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

        // Generate insights
        String strengths = generateStrengths(averageAccuracy, totalSessions);
        String areasForImprovement = generateAreasForImprovement(mistakeBreakdown, averageAccuracy);
        String recommendations = generateRecommendations(mistakeBreakdown, averageAccuracy);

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

    private String generateStrengths(double accuracy, int sessions) {
        List<String> strengths = new ArrayList<>();

        if (accuracy >= 80) {
            strengths.add("Excellent reading accuracy");
        }
        if (sessions >= 5) {
            strengths.add("Consistent practice throughout the week");
        }
        if (accuracy >= 70 && accuracy < 80) {
            strengths.add("Good progress in reading comprehension");
        }

        return strengths.isEmpty() ? "Keep practicing to build strengths" : String.join(". ", strengths);
    }

    private String generateAreasForImprovement(Map<String, Integer> mistakes, double accuracy) {
        List<String> areas = new ArrayList<>();

        if (accuracy < 70) {
            areas.add("Focus on improving overall reading accuracy");
        }

        mistakes.entrySet().stream()
                .sorted((e1, e2) -> Integer.compare(e2.getValue(), e1.getValue()))
                .limit(2)
                .forEach(entry -> {
                    switch (entry.getKey()) {
                        case "MISPRONUNCIATION" -> areas.add("Practice pronunciation of difficult words");
                        case "OMISSION" -> areas.add("Read more slowly to avoid skipping words");
                        case "REVERSAL" -> areas.add("Focus on letter orientation exercises");
                        case "SUBSTITUTION" -> areas.add("Improve word recognition skills");
                    }
                });

        return areas.isEmpty() ? "Continue current learning approach" : String.join(". ", areas);
    }

    private String generateRecommendations(Map<String, Integer> mistakes, double accuracy) {
        List<String> recommendations = new ArrayList<>();

        if (accuracy < 60) {
            recommendations.add("Consider one-on-one tutoring sessions");
            recommendations.add("Use audio-assisted reading materials");
        } else if (accuracy < 75) {
            recommendations.add("Practice with slightly easier content");
            recommendations.add("Use visual aids and highlighting");
        }

        int totalMistakes = mistakes.values().stream().mapToInt(Integer::intValue).sum();
        if (totalMistakes > 20) {
            recommendations.add("Increase daily practice time to 20-30 minutes");
        }

        if (mistakes.getOrDefault("MISPRONUNCIATION", 0) > 5) {
            recommendations.add("Use text-to-speech tools for pronunciation practice");
        }

        return recommendations.isEmpty() ? "Keep up the good work! Continue regular practice."
                : String.join(". ", recommendations);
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
