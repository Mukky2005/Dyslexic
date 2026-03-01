package com.akuralearn.repository;

import com.akuralearn.model.entity.ParentProfile;
import com.akuralearn.model.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ParentProfileRepository extends JpaRepository<ParentProfile, UUID> {
    Optional<ParentProfile> findByUser(User user);
}
