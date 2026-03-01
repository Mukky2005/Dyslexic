package com.akuralearn.repository;

import com.akuralearn.model.entity.AssessmentResult;
import com.akuralearn.model.entity.StudentProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AssessmentResultRepository extends JpaRepository<AssessmentResult, UUID> {

    List<AssessmentResult> findByStudent(StudentProfile student);

    Optional<AssessmentResult> findByStudentAndIsInitial(StudentProfile student, Boolean isInitial);

    List<AssessmentResult> findByStudentOrderByCreatedAtDesc(StudentProfile student);
}
