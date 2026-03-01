package com.akuralearn.model.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Progress Trend entity - auto-generated weekly status
 */
@Entity
@Table(name = "progress_trends")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProgressTrend {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private StudentProfile student;

    @Column(name = "week_number", nullable = false)
    private Integer weekNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "ai_status", nullable = false, length = 10)
    private AIStatus aiStatus;

    @Column(name = "confidence_score", precision = 3, scale = 2)
    private BigDecimal confidenceScore;

    @Column(name = "reason_text", columnDefinition = "TEXT")
    private String reasonText;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "flagged_concerns", columnDefinition = "jsonb")
    private List<String> flaggedConcerns;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "suggested_actions", columnDefinition = "jsonb")
    private List<String> suggestedActions;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public enum AIStatus {
        GREEN, // Stable improvement (score > 0.7)
        YELLOW, // Stagnant (score 0.4-0.7)
        RED // Regression/needs attention (score < 0.4)
    }
}
