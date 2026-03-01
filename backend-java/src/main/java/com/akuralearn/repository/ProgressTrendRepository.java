package com.akuralearn.repository;

import com.akuralearn.model.entity.ProgressTrend;
import com.akuralearn.model.entity.StudentProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ProgressTrendRepository extends JpaRepository<ProgressTrend, UUID> {

    List<ProgressTrend> findByStudent(StudentProfile student);

    List<ProgressTrend> findByStudentOrderByWeekNumberDesc(StudentProfile student);

    Optional<ProgressTrend> findByStudentAndWeekNumber(StudentProfile student, Integer weekNumber);

    List<ProgressTrend> findByAiStatus(ProgressTrend.AIStatus aiStatus);
}
