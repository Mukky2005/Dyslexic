package com.akuralearn.repository;

import com.akuralearn.model.entity.AssessmentSession;
import com.akuralearn.model.entity.StudentProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AssessmentSessionRepository extends JpaRepository<AssessmentSession, UUID> {

    List<AssessmentSession> findByStudent(StudentProfile student);

    List<AssessmentSession> findByStudentAndTestNumber(StudentProfile student, Integer testNumber);

    Optional<AssessmentSession> findByStudentAndTestNumberAndStatus(
            StudentProfile student,
            Integer testNumber,
            AssessmentSession.SessionStatus status);
}
