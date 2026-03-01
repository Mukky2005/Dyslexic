package com.akuralearn.repository;

import com.akuralearn.model.entity.ParentFeedback;
import com.akuralearn.model.entity.StudentProfile;
import com.akuralearn.model.entity.ParentProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ParentFeedbackRepository extends JpaRepository<ParentFeedback, UUID> {

    List<ParentFeedback> findByStudent(StudentProfile student);

    List<ParentFeedback> findByStudentOrderByWeekNumberDesc(StudentProfile student);

    Optional<ParentFeedback> findByStudentAndWeekNumber(StudentProfile student, Integer weekNumber);

    List<ParentFeedback> findByParent(ParentProfile parent);
}
