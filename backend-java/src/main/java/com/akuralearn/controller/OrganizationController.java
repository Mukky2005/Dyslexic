package com.akuralearn.controller;

import com.akuralearn.model.dto.OrganizationCollaborationRequest;
import com.akuralearn.model.dto.OrganizationPublicDTO;
import com.akuralearn.model.dto.TeacherPublicDTO;
import com.akuralearn.model.entity.Organization;
import com.akuralearn.model.entity.OrganizationAdmin;
import com.akuralearn.service.OrganizationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/organizations")
@RequiredArgsConstructor
@Tag(name = "Organizations", description = "Organization collaboration and management endpoints")
public class OrganizationController {

    private final OrganizationService organizationService;

    @PostMapping("/collaboration-request")
    @Operation(summary = "Submit collaboration request (Public endpoint)")
    public ResponseEntity<CollaborationResponse> submitCollaborationRequest(
            @Valid @RequestBody OrganizationCollaborationRequest request) {

        Organization organization = organizationService.submitCollaborationRequest(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(new CollaborationResponse(
                "Collaboration request submitted successfully. You will be notified via email once reviewed.",
                organization.getId(),
                organization.getStatus().name()));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN', 'ORG_ADMIN')")
    @Operation(summary = "Get all organizations")
    public ResponseEntity<List<Organization>> getAllOrganizations() {
        return ResponseEntity.ok(organizationService.getAllOrganizations());
    }

    @GetMapping("/pending")
    @PreAuthorize("hasRole('PLATFORM_ADMIN')")
    @Operation(summary = "Get pending collaboration requests")
    public ResponseEntity<List<Organization>> getPendingRequests() {
        return ResponseEntity.ok(organizationService.getPendingCollaborationRequests());
    }

    @GetMapping("/approved")
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN', 'ORG_ADMIN')")
    @Operation(summary = "Get approved organizations")
    public ResponseEntity<List<Organization>> getApprovedOrganizations() {
        return ResponseEntity.ok(organizationService.getApprovedOrganizations());
    }

    @GetMapping("/active")
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN', 'ORG_ADMIN', 'TEACHER')")
    @Operation(summary = "Get active organizations")
    public ResponseEntity<List<Organization>> getActiveOrganizations() {
        return ResponseEntity.ok(organizationService.getActiveOrganizations());
    }

    @GetMapping("/public")
    @Operation(summary = "Get active organizations (Public ID/Name only)")
    public ResponseEntity<List<OrganizationPublicDTO>> getPublicOrganizations() {
        return ResponseEntity.ok(organizationService.getPublicActiveOrganizations());
    }

    @GetMapping("/{organizationId}/teachers/public")
    @Operation(summary = "Get active teachers for organization (Public ID/Name only)")
    public ResponseEntity<List<TeacherPublicDTO>> getPublicTeachers(@PathVariable UUID organizationId) {
        return ResponseEntity.ok(organizationService.getPublicTeachersForOrganization(organizationId));
    }

    @GetMapping("/{organizationId}")
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN', 'ORG_ADMIN', 'TEACHER')")
    @Operation(summary = "Get organization by ID")
    public ResponseEntity<Organization> getOrganizationById(@PathVariable UUID organizationId) {
        return ResponseEntity.ok(organizationService.getOrganizationById(organizationId));
    }

    @PatchMapping("/{organizationId}/approve")
    @PreAuthorize("hasRole('PLATFORM_ADMIN')")
    @Operation(summary = "Approve collaboration request")
    public ResponseEntity<Organization> approveRequest(
            @PathVariable UUID organizationId,
            @RequestParam(required = false) Integer maxTeachers) {

        Organization organization = organizationService.approveCollaborationRequest(organizationId, maxTeachers);
        return ResponseEntity.ok(organization);
    }

    @PatchMapping("/{organizationId}/reject")
    @PreAuthorize("hasRole('PLATFORM_ADMIN')")
    @Operation(summary = "Reject collaboration request")
    public ResponseEntity<Organization> rejectRequest(
            @PathVariable UUID organizationId,
            @RequestBody RejectRequest request) {

        Organization organization = organizationService.rejectCollaborationRequest(
                organizationId,
                request.rejectionReason());
        return ResponseEntity.ok(organization);
    }

    @PatchMapping("/{organizationId}/activate")
    @PreAuthorize("hasRole('PLATFORM_ADMIN')")
    @Operation(summary = "Activate approved organization")
    public ResponseEntity<Organization> activateOrganization(@PathVariable UUID organizationId) {
        Organization organization = organizationService.activateOrganization(organizationId);
        return ResponseEntity.ok(organization);
    }

    @PostMapping("/{organizationId}/admins")
    @PreAuthorize("hasRole('PLATFORM_ADMIN')")
    @Operation(summary = "Add organization admin")
    public ResponseEntity<OrganizationAdmin> addOrganizationAdmin(
            @PathVariable UUID organizationId,
            @RequestBody AddAdminRequest request) {

        OrganizationAdmin orgAdmin = organizationService.addOrganizationAdmin(
                organizationId,
                request.userId());
        return ResponseEntity.status(HttpStatus.CREATED).body(orgAdmin);
    }

    @GetMapping("/{organizationId}/admins")
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN', 'ORG_ADMIN')")
    @Operation(summary = "Get organization admins")
    public ResponseEntity<List<OrganizationAdmin>> getOrganizationAdmins(@PathVariable UUID organizationId) {
        return ResponseEntity.ok(organizationService.getOrganizationAdmins(organizationId));
    }

    // DTOs
    record CollaborationResponse(String message, UUID organizationId, String status) {
    }

    record RejectRequest(String rejectionReason) {
    }

    record AddAdminRequest(UUID userId) {
    }
}
