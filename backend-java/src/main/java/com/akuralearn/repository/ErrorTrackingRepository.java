package com.akuralearn.repository;

import com.akuralearn.model.entity.ErrorTracking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ErrorTrackingRepository extends JpaRepository<ErrorTracking, UUID> {
    List<ErrorTracking> findByStudentIdOrderByOccurredAtDesc(UUID studentId);
}
