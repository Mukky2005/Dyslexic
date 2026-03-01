package com.akuralearn.service;

import com.akuralearn.model.entity.*;
import com.akuralearn.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FeedbackService {

    private final ParentFeedbackRepository parentFeedbackRepository;
    private final ProgressTrendRepository progressTrendRepository;
    private final TeacherNoteRepository teacherNoteRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final ParentProfileRepository parentProfileRepository;

    /**
     * Submit weekly feedback from parent
     */
    @Transactional
    public ParentFeedback submitWeeklyFeedback(UUID studentProfileId, UUID parentProfileId,
            WeeklyFeedbackRequest request) {
        StudentProfile student = studentProfileRepository.findById(studentProfileId)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        ParentProfile parent = parentProfileRepository.findById(parentProfileId)
                .orElseThrow(() -> new RuntimeException("Parent not found"));

        // Check if feedback for this week already exists
        Optional<ParentFeedback> existing = parentFeedbackRepository
                .findByStudentAndWeekNumber(student, request.weekNumber());

        if (existing.isPresent()) {
            throw new RuntimeException("Feedback for this week already submitted");
        }

        ParentFeedback feedback = ParentFeedback.builder()
                .student(student)
                .parent(parent)
                .weekNumber(request.weekNumber())
                .overallTrend(ParentFeedback.OverallTrend.valueOf(request.overallTrend().toUpperCase()))
                .readingStatus(ParentFeedback.SkillStatus.valueOf(request.readingStatus().toUpperCase()))
                .writingStatus(ParentFeedback.SkillStatus.valueOf(request.writingStatus().toUpperCase()))
                .recognitionStatus(ParentFeedback.SkillStatus.valueOf(request.recognitionStatus().toUpperCase()))
                .timeSpentMinutes(request.timeSpentMinutes())
                .parentComments(request.parentComments())
                .createdAt(LocalDateTime.now())
                .build();

        feedback = parentFeedbackRepository.save(feedback);

        // Auto-generate progress trend based on feedback
        generateProgressTrend(student, request.weekNumber());

        return feedback;
    }

    /**
     * Generate AI-based progress trend from parent feedback
     */
    @Transactional
    public ProgressTrend generateProgressTrend(StudentProfile student, Integer weekNumber) {
        // Get parent feedback for this week
        ParentFeedback feedback = parentFeedbackRepository
                .findByStudentAndWeekNumber(student, weekNumber)
                .orElseThrow(() -> new RuntimeException("Parent feedback not found for week " + weekNumber));

        // Calculate trend score based on feedback
        double trendScore = calculateTrendScore(feedback);

        // Determine AI status based on score
        ProgressTrend.AIStatus aiStatus = determineAIStatus(trendScore);

        // Generate reason text and suggested actions
        String reasonText = generateReasonText(feedback, trendScore);
        List<String> suggestedActions = generateSuggestedActions(feedback, aiStatus);
        List<String> flaggedConcerns = generateFlaggedConcerns(feedback);

        ProgressTrend trend = ProgressTrend.builder()
                .student(student)
                .weekNumber(weekNumber)
                .aiStatus(aiStatus)
                .confidenceScore(BigDecimal.valueOf(trendScore).setScale(2, RoundingMode.HALF_UP))
                .reasonText(reasonText)
                .flaggedConcerns(flaggedConcerns)
                .suggestedActions(suggestedActions)
                .createdAt(LocalDateTime.now()) // Use createdAt instead of generatedAt if field doesn't exist
                .build();

        return progressTrendRepository.save(trend);
    }

    /**
     * Calculate trend score from parent feedback
     * Returns a score between 0.0 and 1.0
     */
    private double calculateTrendScore(ParentFeedback feedback) {
        double score = 0.0;

        // Overall trend weight: 40%
        switch (feedback.getOverallTrend()) {
            case IMPROVING -> score += 0.4;
            case SAME -> score += 0.25;
            case DECLINING -> score += 0.0;
        }

        // Skill statuses weight: 20% each (total 60%)
        score += calculateSkillScore(feedback.getReadingStatus()) * 0.2;
        score += calculateSkillScore(feedback.getWritingStatus()) * 0.2;
        score += calculateSkillScore(feedback.getRecognitionStatus()) * 0.2;

        return Math.min(1.0, Math.max(0.0, score));
    }

    private double calculateSkillScore(ParentFeedback.SkillStatus status) {
        return switch (status) {
            case IMPROVED -> 1.0;
            case SAME -> 0.6;
            case WORSE -> 0.0;
        };
    }

    /**
     * Determine AI status based on trend score
     * 🟢 GREEN: score > 0.7 (Stable improvement)
     * 🟡 YELLOW: score 0.4-0.7 (Stagnant)
     * 🔴 RED: score < 0.4 (Regression/needs attention)
     */
    private ProgressTrend.AIStatus determineAIStatus(double score) {
        if (score > 0.7) {
            return ProgressTrend.AIStatus.GREEN;
        } else if (score >= 0.4) {
            return ProgressTrend.AIStatus.YELLOW;
        } else {
            return ProgressTrend.AIStatus.RED;
        }
    }

    private String generateReasonText(ParentFeedback feedback, double score) {
        StringBuilder reason = new StringBuilder();

        if (score > 0.7) {
            reason.append("Student showing consistent improvement. ");
        } else if (score >= 0.4) {
            reason.append("Student progress is stable but needs more engagement. ");
        } else {
            reason.append("Student showing signs of regression. Immediate attention required. ");
        }

        if (feedback.getOverallTrend() == ParentFeedback.OverallTrend.IMPROVING) {
            reason.append("Overall trend is positive. ");
        } else if (feedback.getOverallTrend() == ParentFeedback.OverallTrend.DECLINING) {
            reason.append("Overall trend is declining. ");
        }

        return reason.toString();
    }

    private List<String> generateSuggestedActions(ParentFeedback feedback, ProgressTrend.AIStatus status) {
        List<String> actions = new ArrayList<>();

        if (status == ProgressTrend.AIStatus.RED) {
            actions.add("Schedule one-on-one session with teacher");
            actions.add("Increase practice time to 30+ minutes daily");
            actions.add("Focus on areas showing decline");
        } else if (status == ProgressTrend.AIStatus.YELLOW) {
            actions.add("Maintain current practice schedule");
            actions.add("Introduce new engaging activities");
            actions.add("Monitor progress closely next week");
        } else {
            actions.add("Continue current approach");
            actions.add("Gradually increase difficulty level");
            actions.add("Celebrate achievements with student");
        }

        // Add specific skill-based actions
        if (feedback.getReadingStatus() == ParentFeedback.SkillStatus.WORSE) {
            actions.add("Focus on reading exercises");
        }
        if (feedback.getWritingStatus() == ParentFeedback.SkillStatus.WORSE) {
            actions.add("Practice writing activities");
        }
        if (feedback.getRecognitionStatus() == ParentFeedback.SkillStatus.WORSE) {
            actions.add("Work on letter/word recognition");
        }

        return actions;
    }

    private List<String> generateFlaggedConcerns(ParentFeedback feedback) {
        List<String> concerns = new ArrayList<>();

        if (feedback.getOverallTrend() == ParentFeedback.OverallTrend.DECLINING) {
            concerns.add("Overall declining trend");
        }
        if (feedback.getReadingStatus() == ParentFeedback.SkillStatus.WORSE) {
            concerns.add("Reading skills declining");
        }
        if (feedback.getWritingStatus() == ParentFeedback.SkillStatus.WORSE) {
            concerns.add("Writing skills declining");
        }
        if (feedback.getRecognitionStatus() == ParentFeedback.SkillStatus.WORSE) {
            concerns.add("Recognition skills declining");
        }
        if (feedback.getTimeSpentMinutes() < 60) {
            concerns.add("Low practice time (< 1 hour/week)");
        }

        if (concerns.isEmpty()) {
            return null;
        }

        return concerns;
    }

    /**
     * Get students ranked by urgency (RED status first)
     */
    public List<StudentPriorityInfo> getStudentsByPriority(UUID teacherId) {
        // Get all progress trends ordered by AI status
        List<ProgressTrend> redTrends = progressTrendRepository.findByAiStatus(ProgressTrend.AIStatus.RED);
        List<ProgressTrend> yellowTrends = progressTrendRepository.findByAiStatus(ProgressTrend.AIStatus.YELLOW);
        List<ProgressTrend> greenTrends = progressTrendRepository.findByAiStatus(ProgressTrend.AIStatus.GREEN);

        List<StudentPriorityInfo> priorityList = new ArrayList<>();

        // Add RED students first
        for (ProgressTrend trend : redTrends) {
            priorityList.add(new StudentPriorityInfo(
                    trend.getStudent().getId(),
                    trend.getStudent().getUser().getName(),
                    trend.getAiStatus().name(),
                    trend.getConfidenceScore().doubleValue(),
                    trend.getWeekNumber(),
                    "HIGH"));
        }

        // Add YELLOW students
        for (ProgressTrend trend : yellowTrends) {
            priorityList.add(new StudentPriorityInfo(
                    trend.getStudent().getId(),
                    trend.getStudent().getUser().getName(),
                    trend.getAiStatus().name(),
                    trend.getConfidenceScore().doubleValue(),
                    trend.getWeekNumber(),
                    "MEDIUM"));
        }

        // Add GREEN students
        for (ProgressTrend trend : greenTrends) {
            priorityList.add(new StudentPriorityInfo(
                    trend.getStudent().getId(),
                    trend.getStudent().getUser().getName(),
                    trend.getAiStatus().name(),
                    trend.getConfidenceScore().doubleValue(),
                    trend.getWeekNumber(),
                    "LOW"));
        }

        return priorityList;
    }

    /**
     * Add teacher note/intervention
     */
    @Transactional
    public TeacherNote addTeacherNote(UUID studentProfileId, UUID teacherProfileId,
            Integer weekNumber, String interventionType, String notes) {
        StudentProfile student = studentProfileRepository.findById(studentProfileId)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        TeacherNote note = TeacherNote.builder()
                .student(student)
                .teacher(student.getTeacher())
                .weekNumber(weekNumber)
                .interventionType(interventionType)
                .notes(notes)
                .createdAt(LocalDateTime.now())
                .build();

        return teacherNoteRepository.save(note);
    }

    /**
     * Get progress trends for a student
     */
    public List<ProgressTrend> getStudentProgressTrends(UUID studentProfileId) {
        StudentProfile student = studentProfileRepository.findById(studentProfileId)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        return progressTrendRepository.findByStudentOrderByWeekNumberDesc(student);
    }

    /**
     * Get parent feedback history for a student
     */
    public List<ParentFeedback> getStudentFeedbackHistory(UUID studentProfileId) {
        StudentProfile student = studentProfileRepository.findById(studentProfileId)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        return parentFeedbackRepository.findByStudentOrderByWeekNumberDesc(student);
    }

    // DTOs
    public record WeeklyFeedbackRequest(
            Integer weekNumber,
            String overallTrend,
            String readingStatus,
            String writingStatus,
            String recognitionStatus,
            Integer timeSpentMinutes,
            String parentComments) {
    }

    public record StudentPriorityInfo(
            UUID studentId,
            String studentName,
            String aiStatus,
            Double confidenceScore,
            Integer weekNumber,
            String priority) {
    }
}
