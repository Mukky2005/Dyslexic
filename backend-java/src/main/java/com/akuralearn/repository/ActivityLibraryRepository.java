package com.akuralearn.repository;

import com.akuralearn.model.entity.ActivityLibrary;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ActivityLibraryRepository extends JpaRepository<ActivityLibrary, UUID> {

    List<ActivityLibrary> findByDyslexiaLevel(ActivityLibrary.DyslexiaLevel dyslexiaLevel);

    List<ActivityLibrary> findByIsActive(Boolean isActive);

    List<ActivityLibrary> findByDyslexiaLevelAndIsActive(
            ActivityLibrary.DyslexiaLevel dyslexiaLevel,
            Boolean isActive);
}
