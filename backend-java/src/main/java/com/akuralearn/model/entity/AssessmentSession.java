package com.akuralearn.model.entity;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Assessment Session entity - tracks individual test sessions (Test 1 and Test
 * 2)
 */
@Entity
@Table(name = "assessment_sessions")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AssessmentSession {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private StudentProfile student;

    @Column(name = "test_number", nullable = false)
    private Integer testNumber; // 1 or 2

    @Column(name = "session_number")
    private Integer sessionNumber; // 1-8 for the 8 session types

    @Column(name = "total_questions")
    @Builder.Default
    private Integer totalQuestions = 20;

    @Column(name = "questions_completed")
    @Builder.Default
    private Integer questionsCompleted = 0;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private SessionStatus status = SessionStatus.IN_PROGRESS;

    @CreatedDate
    @Column(name = "started_at", nullable = false, updatable = false)
    private LocalDateTime startedAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    public enum SessionStatus {
        IN_PROGRESS, COMPLETED
    }
}
