package com.akuralearn.model.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "teacher_profiles")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TeacherProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @OneToOne
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    @Builder.Default
    private TeacherStatus status = TeacherStatus.ACTIVE;

    @Column(name = "student_count")
    @Builder.Default
    private Integer studentCount = 0;

    @Column(name = "max_students")
    @Builder.Default
    private Integer maxStudents = 15;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public enum TeacherStatus {
        ACTIVE, INACTIVE, SUSPENDED
    }
}
