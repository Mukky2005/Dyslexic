package com.akuralearn.model.entity;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Reading Attempt - Student's attempt at reading a pattern
 */
@Entity
@Table(name = "reading_attempts")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReadingAttempt {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne
    @JoinColumn(name = "reading_pattern_id", nullable = false)
    private ReadingPattern readingPattern;

    @ManyToOne
    @JoinColumn(name = "student_id", nullable = false)
    private User student;

    @Column(name = "spoken_text", columnDefinition = "TEXT")
    private String spokenText;

    @Column(name = "accuracy_score", precision = 5, scale = 2)
    private BigDecimal accuracyScore; // 0-100

    @Column(name = "match_percentage", precision = 5, scale = 2)
    private BigDecimal matchPercentage;

    @Column(name = "duration_seconds")
    private Integer durationSeconds;

    @Column(name = "is_passed")
    private Boolean isPassed = false;

    @Column(name = "mistakes_count")
    private Integer mistakesCount = 0;

    @Column(name = "audio_file_path")
    private String audioFilePath;

    @CreatedDate
    @Column(name = "attempted_at", nullable = false, updatable = false)
    private LocalDateTime attemptedAt;
}
