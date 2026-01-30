package com.akuralearn.model.entity;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Reading Mistake - Individual mistakes made during reading
 */
@Entity
@Table(name = "reading_mistakes")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReadingMistake {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne
    @JoinColumn(name = "reading_attempt_id", nullable = false)
    private ReadingAttempt readingAttempt;

    @ManyToOne
    @JoinColumn(name = "student_id", nullable = false)
    private User student;

    @Column(name = "expected_word", length = 100)
    private String expectedWord;

    @Column(name = "spoken_word", length = 100)
    private String spokenWord;

    @Column(name = "mistake_type", length = 50)
    private String mistakeType; // MISPRONUNCIATION, OMISSION, SUBSTITUTION, REVERSAL

    @Column(name = "word_position")
    private Integer wordPosition;

    @Column(name = "occurrence_count")
    private Integer occurrenceCount = 1;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "resolved")
    private Boolean resolved = false;
}
