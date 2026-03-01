package com.akuralearn.controller;

import com.akuralearn.model.entity.ActivityLibrary;
import com.akuralearn.model.entity.AssignedActivity;
import com.akuralearn.service.ActivityService;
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
@RequestMapping("/api/v1/activities")
@RequiredArgsConstructor
@Tag(name = "Activities", description = "Activity library and assignment endpoints")
public class ActivityController {

    private final ActivityService activityService;

    @GetMapping("/library")
    @PreAuthorize("hasAnyRole('TEACHER', 'PARENT', 'PLATFORM_ADMIN')")
    @Operation(summary = "Get all active activities from library")
    public ResponseEntity<List<ActivityLibrary>> getAllActivities() {
        return ResponseEntity.ok(activityService.getAllActivities());
    }

    @GetMapping("/library/by-level/{dyslexiaLevel}")
    @PreAuthorize("hasAnyRole('TEACHER', 'PARENT', 'PLATFORM_ADMIN')")
    @Operation(summary = "Get activities by dyslexia level")
    public ResponseEntity<List<ActivityLibrary>> getActivitiesByLevel(@PathVariable String dyslexiaLevel) {
        return ResponseEntity.ok(activityService.getActivitiesByLevel(dyslexiaLevel));
    }

    @PostMapping("/assign")
    @PreAuthorize("hasRole('TEACHER')")
    @Operation(summary = "Assign activity to student")
    public ResponseEntity<AssignedActivity> assignActivity(@Valid @RequestBody AssignActivityRequest request) {
        AssignedActivity assigned = activityService.assignActivityToStudent(
                request.teacherProfileId(),
                request.studentProfileId(),
                request.activityId());
        return ResponseEntity.status(HttpStatus.CREATED).body(assigned);
    }

    @GetMapping("/assigned/student/{studentProfileId}")
    @PreAuthorize("hasAnyRole('STUDENT', 'TEACHER', 'PARENT')")
    @Operation(summary = "Get assigned activities for a student")
    public ResponseEntity<List<AssignedActivity>> getStudentActivities(@PathVariable UUID studentProfileId) {
        return ResponseEntity.ok(activityService.getStudentActivities(studentProfileId));
    }

    @PatchMapping("/assigned/{assignedActivityId}/status")
    @PreAuthorize("hasAnyRole('STUDENT', 'TEACHER')")
    @Operation(summary = "Update activity status")
    public ResponseEntity<AssignedActivity> updateActivityStatus(
            @PathVariable UUID assignedActivityId,
            @RequestBody UpdateStatusRequest request) {

        AssignedActivity updated = activityService.updateActivityStatus(assignedActivityId, request.status());
        return ResponseEntity.ok(updated);
    }

    @PatchMapping("/assigned/{assignedActivityId}/feedback")
    @PreAuthorize("hasRole('PARENT')")
    @Operation(summary = "Add parent feedback to activity")
    public ResponseEntity<AssignedActivity> addParentFeedback(
            @PathVariable UUID assignedActivityId,
            @RequestBody FeedbackRequest request) {

        AssignedActivity updated = activityService.addParentFeedback(assignedActivityId, request.feedback());
        return ResponseEntity.ok(updated);
    }

    @PostMapping("/library")
    @PreAuthorize("hasRole('PLATFORM_ADMIN')")
    @Operation(summary = "Create new activity in library (Admin only)")
    public ResponseEntity<ActivityLibrary> createActivity(
            @Valid @RequestBody ActivityService.CreateActivityRequest request) {
        ActivityLibrary activity = activityService.createActivity(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(activity);
    }

    // DTOs
    record AssignActivityRequest(UUID teacherProfileId, UUID studentProfileId, UUID activityId) {
    }

    record UpdateStatusRequest(String status) {
    }

    record FeedbackRequest(String feedback) {
    }
}
