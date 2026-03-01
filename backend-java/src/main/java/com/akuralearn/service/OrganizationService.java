package com.akuralearn.service;

import com.akuralearn.model.dto.OrganizationCollaborationRequest;
import com.akuralearn.model.entity.Organization;
import com.akuralearn.model.entity.OrganizationAdmin;
import com.akuralearn.model.entity.User;
import com.akuralearn.repository.OrganizationAdminRepository;
import com.akuralearn.repository.OrganizationRepository;
import com.akuralearn.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrganizationService {

    private final OrganizationRepository organizationRepository;
    private final OrganizationAdminRepository organizationAdminRepository;
    private final UserRepository userRepository;
    private final com.akuralearn.repository.TeacherProfileRepository teacherProfileRepository;

    @Transactional
    public Organization submitCollaborationRequest(OrganizationCollaborationRequest request) {
        // Check if organization with same email already exists
        if (organizationRepository.findByOfficialEmail(request.getOfficialEmail()).isPresent()) {
            throw new RuntimeException("Organization with this email already exists");
        }

        Organization organization = Organization.builder().name(request.getOrganizationName())
                .type(Organization.OrganizationType.valueOf(request.getType().toUpperCase()))
                .district(request.getDistrict()).state(request.getState()).officialEmail(request.getOfficialEmail())
                .contactPersonName(request.getContactPersonName()).phone(request.getPhone())
                .verifiedDocumentsUrl(request.getVerificationDocumentsUrl())
                .status(Organization.OrganizationStatus.ACTIVE) // Auto-active for hackathon/demo
                .approvalDate(LocalDateTime.now()) // Set approval date immediately
                .build();

        return organizationRepository.save(organization);
    }

    public List<Organization> getPendingCollaborationRequests() {
        return organizationRepository.findByStatus(Organization.OrganizationStatus.PENDING);
    }

    public List<Organization> getAllOrganizations() {
        return organizationRepository.findAll();
    }

    @Transactional
    public Organization approveCollaborationRequest(UUID organizationId, Integer maxTeachers) {
        Organization organization = organizationRepository.findById(organizationId)
                .orElseThrow(() -> new RuntimeException("Organization not found"));

        if (organization.getStatus() != Organization.OrganizationStatus.PENDING) {
            throw new RuntimeException("Organization is not in pending status");
        }

        organization.setStatus(Organization.OrganizationStatus.APPROVED);
        organization.setApprovalDate(LocalDateTime.now());
        organization.setMaxTeachers(maxTeachers != null ? maxTeachers : 15);

        return organizationRepository.save(organization);
    }

    @Transactional
    public Organization rejectCollaborationRequest(UUID organizationId, String rejectionReason) {
        Organization organization = organizationRepository.findById(organizationId)
                .orElseThrow(() -> new RuntimeException("Organization not found"));

        if (organization.getStatus() != Organization.OrganizationStatus.PENDING) {
            throw new RuntimeException("Organization is not in pending status");
        }

        organization.setStatus(Organization.OrganizationStatus.REJECTED);
        organization.setRejectionReason(rejectionReason);

        return organizationRepository.save(organization);
    }

    @Transactional
    public Organization activateOrganization(UUID organizationId) {
        Organization organization = organizationRepository.findById(organizationId)
                .orElseThrow(() -> new RuntimeException("Organization not found"));

        if (organization.getStatus() != Organization.OrganizationStatus.APPROVED) {
            throw new RuntimeException("Organization must be approved first");
        }

        organization.setStatus(Organization.OrganizationStatus.ACTIVE);
        return organizationRepository.save(organization);
    }

    @Transactional
    public OrganizationAdmin addOrganizationAdmin(UUID organizationId, UUID userId) {
        Organization organization = organizationRepository.findById(organizationId)
                .orElseThrow(() -> new RuntimeException("Organization not found"));

        User user = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("User not found"));

        if (user.getRole() != User.UserRole.ORG_ADMIN) {
            throw new RuntimeException("User must have ORG_ADMIN role");
        }

        // Check if already admin
        if (organizationAdminRepository.findByOrganizationAndUser(organization, user).isPresent()) {
            throw new RuntimeException("User is already an admin of this organization");
        }

        OrganizationAdmin orgAdmin = OrganizationAdmin.builder().organization(organization).user(user).build();

        return organizationAdminRepository.save(orgAdmin);
    }

    public List<OrganizationAdmin> getOrganizationAdmins(UUID organizationId) {
        Organization organization = organizationRepository.findById(organizationId)
                .orElseThrow(() -> new RuntimeException("Organization not found"));

        return organizationAdminRepository.findByOrganization(organization);
    }

    public Organization getOrganizationById(UUID organizationId) {
        return organizationRepository.findById(organizationId)
                .orElseThrow(() -> new RuntimeException("Organization not found"));
    }

    public List<Organization> getApprovedOrganizations() {
        return organizationRepository.findByStatus(Organization.OrganizationStatus.APPROVED);
    }

    public List<Organization> getActiveOrganizations() {
        return organizationRepository.findByStatus(Organization.OrganizationStatus.ACTIVE);
    }

    public List<com.akuralearn.model.dto.OrganizationPublicDTO> getPublicActiveOrganizations() {
        return organizationRepository.findByStatus(Organization.OrganizationStatus.ACTIVE).stream()
                .map(org -> com.akuralearn.model.dto.OrganizationPublicDTO.builder().id(org.getId()).name(org.getName())
                        .type(org.getType().name()).build())
                .toList();
    }

    public List<com.akuralearn.model.dto.TeacherPublicDTO> getPublicTeachersForOrganization(UUID organizationId) {
        return teacherProfileRepository
                .findByOrganizationIdAndStatus(organizationId,
                        com.akuralearn.model.entity.TeacherProfile.TeacherStatus.ACTIVE)
                .stream().map(teacher -> com.akuralearn.model.dto.TeacherPublicDTO.builder()
                        .id(teacher.getId().toString()).fullName(teacher.getUser().getName()).build())
                .toList();
    }
}
