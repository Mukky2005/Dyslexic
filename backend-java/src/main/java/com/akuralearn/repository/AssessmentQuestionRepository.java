package com.akuralearn.repository;

import com.akuralearn.model.entity.AssessmentQuestion;
import com.akuralearn.model.entity.AssessmentSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface AssessmentQuestionRepository extends JpaRepository<AssessmentQuestion, UUID> {

    List<AssessmentQuestion> findByAssessmentSession(AssessmentSession session);

    List<AssessmentQuestion> findByAssessmentSessionOrderByQuestionNumberAsc(AssessmentSession session);
}
