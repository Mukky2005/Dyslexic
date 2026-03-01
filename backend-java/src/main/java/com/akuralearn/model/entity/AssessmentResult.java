package com.akuralearn.model.entity;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Assessment Result entity - final assessment results and classification
 */
@Entity
@Table(name = "assessment_results")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AssessmentResult {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private StudentProfile student;

    @Column(name = "test_1_score", precision = 3, scale = 2)
    private BigDecimal test1Score;

    @Column(name = "test_2_score", precision = 3, scale = 2)
    private BigDecimal test2Score;

    @Column(name = "combined_score", precision = 3, scale = 2)
    private BigDecimal combinedScore;

    @Enumerated(EnumType.STRING)
    @Column(name = "dyslexia_level", length = 20)
    private DyslexiaLevel dyslexiaLevel;

    @Column(name = "is_initial")
    @Builder.Default
    private Boolean isInitial = true;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public enum DyslexiaLevel {
        NORMAL, // Score > 0.8
        LOW_LEVEL, // Score 0.7-0.8
        MID_LEVEL, // Score 0.5-0.7
        HIGH_LEVEL // Score < 0.5
    }
}
