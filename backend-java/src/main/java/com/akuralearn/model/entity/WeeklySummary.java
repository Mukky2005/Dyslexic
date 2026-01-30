package com.akuralearn.model.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

/**
 * Weekly Summary - Comprehensive weekly report for parents/teachers
 */
@Entity
@Table(name = "weekly_summaries")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WeeklySummary {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne
    @JoinColumn(name = "student_id", nullable = false)
    private User student;

    @Column(name = "week_start_date", nullable = false)
    private LocalDate weekStartDate;

    @Column(name = "week_end_date", nullable = false)
    private LocalDate weekEndDate;

    @Column(name = "total_reading_sessions")
    private Integer totalReadingSessions = 0;

    @Column(name = "total_mistakes")
    private Integer totalMistakes = 0;

    @Column(name = "average_accuracy")
    private Double averageAccuracy;

    @Column(name = "total_time_spent")
    private Integer totalTimeSpent; // in minutes

    @Column(name = "words_read")
    private Integer wordsRead = 0;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "mistake_breakdown", columnDefinition = "jsonb")
    private Map<String, Integer> mistakeBreakdown;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "common_mistakes", columnDefinition = "jsonb")
    private Map<String, Object> commonMistakes;

    @Column(name = "improvement_percentage")
    private Double improvementPercentage;

    @Column(columnDefinition = "TEXT")
    private String strengths;

    @Column(name = "areas_for_improvement", columnDefinition = "TEXT")
    private String areasForImprovement;

    @Column(columnDefinition = "TEXT")
    private String recommendations;

    @Column(name = "pdf_file_path")
    private String pdfFilePath;

    @CreatedDate
    @Column(name = "generated_at", nullable = false, updatable = false)
    private LocalDateTime generatedAt;

    @Column(name = "generated_by")
    private UUID generatedBy; // Teacher or system
}
