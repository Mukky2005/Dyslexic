package com.akuralearn.repository;

import com.akuralearn.model.entity.ReadingMistake;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface ReadingMistakeRepository extends JpaRepository<ReadingMistake, UUID> {

    List<ReadingMistake> findByStudentIdAndResolvedFalse(UUID studentId);

    List<ReadingMistake> findByReadingAttemptId(UUID attemptId);

    @Query("SELECT rm FROM ReadingMistake rm WHERE rm.student.id = :studentId AND rm.createdAt BETWEEN :startDate AND :endDate")
    List<ReadingMistake> findByStudentIdAndDateRange(UUID studentId, LocalDateTime startDate, LocalDateTime endDate);

    @Query("SELECT rm.mistakeType, COUNT(rm) FROM ReadingMistake rm WHERE rm.student.id = :studentId GROUP BY rm.mistakeType")
    List<Object[]> getMistakeTypeDistribution(UUID studentId);
}
