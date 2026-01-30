package com.akuralearn.repository;

import com.akuralearn.model.entity.ReadingPattern;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ReadingPatternRepository extends JpaRepository<ReadingPattern, UUID> {

    List<ReadingPattern> findByStudentIdAndIsActiveTrue(UUID studentId);

    List<ReadingPattern> findByDifficultyLevelAndLanguageAndIsActiveTrue(String difficultyLevel, String language);
}
