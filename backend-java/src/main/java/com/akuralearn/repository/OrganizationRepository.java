package com.akuralearn.repository;

import com.akuralearn.model.entity.Organization;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface OrganizationRepository extends JpaRepository<Organization, UUID> {

    Optional<Organization> findByOfficialEmail(String officialEmail);

    List<Organization> findByStatus(Organization.OrganizationStatus status);

    List<Organization> findByDistrictAndState(String district, String state);
}
