package com.akuralearn.model.entity;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "student_profiles")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @OneToOne
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "teacher_id", nullable = false)
    private TeacherProfile teacher;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @Column(name = "date_of_birth", nullable = false)
    private java.time.LocalDate dateOfBirth;

    @Column(name = "age")
    private Integer age; // Calculated from date_of_birth

    @Column(name = "student_id_string", unique = true, length = 50)
    private String studentIdString;

    @Enumerated(EnumType.STRING)
    @Column(name = "dyslexia_level", length = 20)
    private DyslexiaLevel dyslexiaLevel;

    @Column(name = "dyslexia_severity_score", precision = 3, scale = 2)
    private java.math.BigDecimal dyslexiaSeverityScore;

    @Builder.Default
    @Column(name = "learning_weeks")
    private Integer learningWeeks = 0;

    @Builder.Default
    @Column(name = "consecutive_learning_days")
    private Integer consecutiveLearningDays = 0;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    @Builder.Default
    private StudentStatus status = StudentStatus.ACTIVE;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public enum DyslexiaLevel {
        NORMAL, LOW_LEVEL, MID_LEVEL, HIGH_LEVEL
    }

    public enum StudentStatus {
        ACTIVE, INACTIVE
    }
}
