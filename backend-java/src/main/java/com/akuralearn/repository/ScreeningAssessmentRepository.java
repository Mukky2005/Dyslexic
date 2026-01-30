package com.akuralearn.repository;

import com.akuralearn.model.entity.ScreeningAssessment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ScreeningAssessmentRepository extends JpaRepository<ScreeningAssessment, UUID> {

    List<ScreeningAssessment> findByStudentIdOrderByAssessmentDateDesc(UUID studentId);

    Optional<ScreeningAssessment> findFirstByStudentIdOrderByAssessmentDateDesc(UUID studentId);
}
