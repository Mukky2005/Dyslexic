package com.akuralearn.model.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

/**
 * Report entity - generated reports storage
 */
@Entity
@Table(name = "reports")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Report {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private StudentProfile student;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "generated_by_user_id")
    private User generatedBy;

    @Enumerated(EnumType.STRING)
    @Column(name = "report_type", length = 20)
    private ReportType reportType;

    @Enumerated(EnumType.STRING)
    @Column(name = "for_role", length = 20)
    private ForRole forRole;

    @Column(name = "data_start_date", nullable = false)
    private LocalDate dataStartDate;

    @Column(name = "data_end_date", nullable = false)
    private LocalDate dataEndDate;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "report_content", columnDefinition = "jsonb")
    private Map<String, Object> reportContent;

    @Column(name = "pdf_url", length = 500)
    private String pdfUrl;

    @CreatedDate
    @Column(name = "generated_at", nullable = false, updatable = false)
    private LocalDateTime generatedAt;

    public enum ReportType {
        WEEKLY, MONTHLY
    }

    public enum ForRole {
        TEACHER, PARENT
    }
}
