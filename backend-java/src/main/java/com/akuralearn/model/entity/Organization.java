package com.akuralearn.model.entity;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Organization entity - represents schools and NGOs
 */
@Entity
@Table(name = "organizations")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Organization {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private OrganizationType type;

    @Column(nullable = false, length = 100)
    private String district;

    @Column(nullable = false, length = 100)
    private String state;

    @Column(name = "official_email", nullable = false)
    private String officialEmail;

    @Column(name = "contact_person_name")
    private String contactPersonName;

    @Column(length = 20)
    private String phone;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private OrganizationStatus status = OrganizationStatus.PENDING;

    @Column(name = "verified_documents_url", columnDefinition = "TEXT")
    private String verifiedDocumentsUrl;

    @Column(name = "rejection_reason", columnDefinition = "TEXT")
    private String rejectionReason;

    @Column(name = "approval_date")
    private LocalDateTime approvalDate;

    @Builder.Default
    @Column(name = "max_teachers")
    private Integer maxTeachers = 15;

    @Builder.Default
    @Column(name = "current_teachers_count")
    private Integer currentTeachersCount = 0;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public enum OrganizationType {
        SCHOOL, NGO, GOVT_SCHOOL
    }

    public enum OrganizationStatus {
        PENDING, APPROVED, REJECTED, ACTIVE, INACTIVE
    }
}
