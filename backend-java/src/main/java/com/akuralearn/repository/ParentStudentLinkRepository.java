package com.akuralearn.repository;

import com.akuralearn.model.entity.ParentStudentLink;
import com.akuralearn.model.entity.ParentProfile;
import com.akuralearn.model.entity.StudentProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ParentStudentLinkRepository extends JpaRepository<ParentStudentLink, UUID> {

    List<ParentStudentLink> findByParent(ParentProfile parent);

    List<ParentStudentLink> findByStudent(StudentProfile student);

    Optional<ParentStudentLink> findByParentAndStudent(ParentProfile parent, StudentProfile student);
}
