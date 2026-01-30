package com.akuralearn.repository;

import com.akuralearn.model.entity.ReadingAttempt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface ReadingAttemptRepository extends JpaRepository<ReadingAttempt, UUID> {

    List<ReadingAttempt> findByStudentIdOrderByAttemptedAtDesc(UUID studentId);

    List<ReadingAttempt> findByReadingPatternId(UUID readingPatternId);

    @Query("SELECT ra FROM ReadingAttempt ra WHERE ra.student.id = :studentId AND ra.attemptedAt BETWEEN :startDate AND :endDate")
    List<ReadingAttempt> findByStudentIdAndDateRange(UUID studentId, LocalDateTime startDate, LocalDateTime endDate);
}
