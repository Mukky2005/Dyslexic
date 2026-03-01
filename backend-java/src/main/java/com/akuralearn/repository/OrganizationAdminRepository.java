package com.akuralearn.repository;

import com.akuralearn.model.entity.OrganizationAdmin;
import com.akuralearn.model.entity.Organization;
import com.akuralearn.model.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface OrganizationAdminRepository extends JpaRepository<OrganizationAdmin, UUID> {

    List<OrganizationAdmin> findByOrganization(Organization organization);

    Optional<OrganizationAdmin> findByOrganizationAndUser(Organization organization, User user);

    List<OrganizationAdmin> findByUser(User user);
}
