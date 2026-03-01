package com.akuralearn.service;

import com.akuralearn.model.entity.*;
import com.akuralearn.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ActivityService {

    private final ActivityLibraryRepository activityLibraryRepository;
    private final AssignedActivityRepository assignedActivityRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final TeacherProfileRepository teacherProfileRepository;

    /**
     * Get all activities from library
     */
    public List<ActivityLibrary> getAllActivities() {
        return activityLibraryRepository.findByIsActive(true);
    }

    /**
     * Get activities by dyslexia level
     */
    public List<ActivityLibrary> getActivitiesByLevel(String dyslexiaLevel) {
        ActivityLibrary.DyslexiaLevel level = ActivityLibrary.DyslexiaLevel.valueOf(dyslexiaLevel.toUpperCase());
        return activityLibraryRepository.findByDyslexiaLevelAndIsActive(level, true);
    }

    /**
     * Assign activity to student
     */
    @Transactional
    public AssignedActivity assignActivityToStudent(UUID teacherProfileId, UUID studentProfileId,
            UUID activityId) {
        TeacherProfile teacher = teacherProfileRepository.findById(teacherProfileId)
                .orElseThrow(() -> new RuntimeException("Teacher not found"));

        StudentProfile student = studentProfileRepository.findById(studentProfileId)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        ActivityLibrary activity = activityLibraryRepository.findById(activityId)
                .orElseThrow(() -> new RuntimeException("Activity not found"));

        // Validate teacher owns this student
        if (!student.getTeacher().getId().equals(teacherProfileId)) {
            throw new RuntimeException("Teacher does not have access to this student");
        }

        AssignedActivity assignedActivity = AssignedActivity.builder()
                .student(student)
                .teacher(teacher)
                .activity(activity)
                .assignedDate(LocalDate.now())
                .status(AssignedActivity.ActivityStatus.NOT_STARTED)
                .build();

        return assignedActivityRepository.save(assignedActivity);
    }

    /**
     * Get assigned activities for a student
     */
    public List<AssignedActivity> getStudentActivities(UUID studentProfileId) {
        StudentProfile student = studentProfileRepository.findById(studentProfileId)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        return assignedActivityRepository.findByStudentOrderByAssignedDateDesc(student);
    }

    /**
     * Update activity status
     */
    @Transactional
    public AssignedActivity updateActivityStatus(UUID assignedActivityId, String status) {
        AssignedActivity activity = assignedActivityRepository.findById(assignedActivityId)
                .orElseThrow(() -> new RuntimeException("Assigned activity not found"));

        AssignedActivity.ActivityStatus newStatus = AssignedActivity.ActivityStatus.valueOf(status.toUpperCase());
        activity.setStatus(newStatus);

        if (newStatus == AssignedActivity.ActivityStatus.COMPLETED) {
            activity.setCompletionDate(LocalDate.now());
        }

        return assignedActivityRepository.save(activity);
    }

    /**
     * Add parent feedback to completed activity
     */
    @Transactional
    public AssignedActivity addParentFeedback(UUID assignedActivityId, String feedback) {
        AssignedActivity activity = assignedActivityRepository.findById(assignedActivityId)
                .orElseThrow(() -> new RuntimeException("Assigned activity not found"));

        activity.setParentFeedback(feedback);
        return assignedActivityRepository.save(activity);
    }

    /**
     * Create new activity in library (admin only)
     */
    @Transactional
    public ActivityLibrary createActivity(CreateActivityRequest request) {
        ActivityLibrary activity = ActivityLibrary.builder()
                .name(request.name())
                .objective(request.objective())
                .instructions(request.instructions())
                .expectedOutcomes(request.expectedOutcomes())
                .materialsNeeded(request.materialsNeeded())
                .durationMinutes(request.durationMinutes())
                .dyslexiaLevel(ActivityLibrary.DyslexiaLevel.valueOf(request.dyslexiaLevel().toUpperCase()))
                .isActive(true)
                .build();

        return activityLibraryRepository.save(activity);
    }

    // DTOs
    public record CreateActivityRequest(
            String name,
            String objective,
            String instructions,
            String expectedOutcomes,
            String materialsNeeded,
            Integer durationMinutes,
            String dyslexiaLevel) {
    }
}
