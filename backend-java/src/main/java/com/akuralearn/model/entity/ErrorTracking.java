package com.akuralearn.model.entity;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Error Tracking - Detailed tracking of errors during learning
 */
@Entity
@Table(name = "error_tracking")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ErrorTracking {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne
    @JoinColumn(name = "student_id", nullable = false)
    private User student;

    @ManyToOne
    @JoinColumn(name = "session_id")
    private LearningSession session;

    @Column(name = "error_type", length = 50)
    private String errorType; // PHONETIC, VISUAL, MEMORY

    @Column(name = "context", length = 500)
    private String context;

    @Column(name = "user_input", length = 100)
    private String userInput;

    @Column(name = "expected_input", length = 100)
    private String expectedInput;

    @CreatedDate
    @Column(name = "occurred_at", nullable = false)
    private LocalDateTime occurredAt;
}
