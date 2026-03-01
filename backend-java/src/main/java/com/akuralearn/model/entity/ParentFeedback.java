package com.akuralearn.model.entity;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Parent Feedback entity - weekly parent feedback submissions
 */
@Entity
@Table(name = "parent_feedback")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ParentFeedback {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private StudentProfile student;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id", nullable = false)
    private ParentProfile parent;

    @Column(name = "week_number", nullable = false)
    private Integer weekNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "overall_trend", nullable = false, length = 20)
    private OverallTrend overallTrend;

    @Enumerated(EnumType.STRING)
    @Column(name = "reading_status", nullable = false, length = 20)
    private SkillStatus readingStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "writing_status", nullable = false, length = 20)
    private SkillStatus writingStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "recognition_status", nullable = false, length = 20)
    private SkillStatus recognitionStatus;

    @Column(name = "time_spent_minutes")
    private Integer timeSpentMinutes;

    @Column(name = "parent_comments", columnDefinition = "TEXT")
    private String parentComments;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public enum OverallTrend {
        IMPROVING, SAME, DECLINING
    }

    public enum SkillStatus {
        IMPROVED, SAME, WORSE
    }
}
