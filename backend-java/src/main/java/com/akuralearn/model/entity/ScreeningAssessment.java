package com.akuralearn.model.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@Entity
@Table(name = "screening_assessments")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ScreeningAssessment {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne
    @JoinColumn(name = "student_id", nullable = false)
    private User student;

    @Column(name = "assessment_date")
    private LocalDateTime assessmentDate;

    private Boolean completed = false;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @Column(name = "total_duration")
    private Integer totalDuration;

    // Risk Indicators
    @Column(name = "phonetic_indicator", precision = 3, scale = 2)
    private BigDecimal phoneticIndicator;

    @Column(name = "visual_indicator", precision = 3, scale = 2)
    private BigDecimal visualIndicator;

    @Column(name = "memory_indicator", precision = 3, scale = 2)
    private BigDecimal memoryIndicator;

    @Column(name = "fluency_indicator", precision = 3, scale = 2)
    private BigDecimal fluencyIndicator;

    @Column(name = "risk_level", length = 20)
    private String riskLevel;

    @Column(name = "risk_score", precision = 3, scale = 2)
    private BigDecimal riskScore;

    @Column(name = "recommended_track", length = 100)
    private String recommendedTrack;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private Map<String, Object> responses;

    @Column(name = "created_at")
    private LocalDateTime createdAt;
}
