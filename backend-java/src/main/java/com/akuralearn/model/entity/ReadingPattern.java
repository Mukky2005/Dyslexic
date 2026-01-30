package com.akuralearn.model.entity;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Reading Pattern - AI-suggested content for students to read aloud
 */
@Entity
@Table(name = "reading_patterns")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReadingPattern {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne
    @JoinColumn(name = "student_id", nullable = false)
    private User student;

    @Column(name = "content_text", columnDefinition = "TEXT", nullable = false)
    private String contentText;

    @Column(name = "difficulty_level", length = 20)
    private String difficultyLevel; // BEGINNER, INTERMEDIATE, ADVANCED

    @Column(length = 10)
    private String language; // ta, en

    @Column(name = "ai_suggested")
    private Boolean aiSuggested = true;

    @Column(name = "expected_duration")
    private Integer expectedDuration; // in seconds

    @Column(name = "word_count")
    private Integer wordCount;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "is_active")
    private Boolean isActive = true;
}
