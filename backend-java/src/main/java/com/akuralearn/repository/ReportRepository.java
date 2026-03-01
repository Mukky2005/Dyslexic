package com.akuralearn.repository;

import com.akuralearn.model.entity.Report;
import com.akuralearn.model.entity.StudentProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ReportRepository extends JpaRepository<Report, UUID> {

    List<Report> findByStudent(StudentProfile student);

    List<Report> findByStudentOrderByGeneratedAtDesc(StudentProfile student);

    List<Report> findByStudentAndReportType(StudentProfile student, Report.ReportType reportType);

    List<Report> findByStudentAndForRole(StudentProfile student, Report.ForRole forRole);
}
