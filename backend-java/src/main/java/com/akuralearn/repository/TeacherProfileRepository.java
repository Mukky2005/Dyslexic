package com.akuralearn.repository;

import com.akuralearn.model.entity.TeacherProfile;
import com.akuralearn.model.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface TeacherProfileRepository extends JpaRepository<TeacherProfile, UUID> {
    List<TeacherProfile> findByOrganizationIdAndStatus(UUID organizationId, TeacherProfile.TeacherStatus status);

    Optional<TeacherProfile> findByUser(User user);
}
