package com.akuralearn.repository;

import com.akuralearn.model.entity.WeeklySummary;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface WeeklySummaryRepository extends JpaRepository<WeeklySummary, UUID> {

    List<WeeklySummary> findByStudentIdOrderByWeekStartDateDesc(UUID studentId);

    Optional<WeeklySummary> findByStudentIdAndWeekStartDate(UUID studentId, LocalDate weekStartDate);

    List<WeeklySummary> findByWeekStartDateBetween(LocalDate startDate, LocalDate endDate);
}
