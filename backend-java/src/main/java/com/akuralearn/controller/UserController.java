package com.akuralearn.controller;

import com.akuralearn.model.entity.User;
import com.akuralearn.repository.UserRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * User management endpoints
 * Note: Profile setup is now handled by role-specific registration in
 * AuthController
 */
@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@Tag(name = "Users", description = "User management endpoints")
public class UserController {

        private final UserRepository userRepository;

        @GetMapping("/{userId}")
        @PreAuthorize("isAuthenticated()")
        @Operation(summary = "Get user by ID")
        public ResponseEntity<UserResponse> getUser(@PathVariable UUID userId) {
                User user = userRepository.findById(userId)
                                .orElseThrow(() -> new RuntimeException("User not found"));

                return ResponseEntity.ok(new UserResponse(
                                user.getId(),
                                user.getEmail(),
                                user.getRole().name(),
                                user.getName(),
                                user.getPhone(),
                                user.getProfilePictureUrl(),
                                user.getCreatedAt(),
                                user.getLastLogin()));
        }

        @GetMapping("/students")
        @PreAuthorize("hasAnyRole('TEACHER', 'PLATFORM_ADMIN')")
        @Operation(summary = "List all students")
        public ResponseEntity<List<UserResponse>> listStudents() {
                List<UserResponse> students = userRepository.findAll().stream()
                                .filter(u -> u.getRole() == User.UserRole.STUDENT)
                                .map(user -> new UserResponse(
                                                user.getId(),
                                                user.getEmail(),
                                                user.getRole().name(),
                                                user.getName(),
                                                user.getPhone(),
                                                user.getProfilePictureUrl(),
                                                user.getCreatedAt(),
                                                user.getLastLogin()))
                                .collect(Collectors.toList());

                return ResponseEntity.ok(students);
        }

        @GetMapping("/teachers")
        @PreAuthorize("hasAnyRole('ORG_ADMIN', 'PLATFORM_ADMIN')")
        @Operation(summary = "List all teachers")
        public ResponseEntity<List<UserResponse>> listTeachers() {
                List<UserResponse> teachers = userRepository.findAll().stream()
                                .filter(u -> u.getRole() == User.UserRole.TEACHER)
                                .map(user -> new UserResponse(
                                                user.getId(),
                                                user.getEmail(),
                                                user.getRole().name(),
                                                user.getName(),
                                                user.getPhone(),
                                                user.getProfilePictureUrl(),
                                                user.getCreatedAt(),
                                                user.getLastLogin()))
                                .collect(Collectors.toList());

                return ResponseEntity.ok(teachers);
        }

        @GetMapping("/parents")
        @PreAuthorize("hasAnyRole('TEACHER', 'PLATFORM_ADMIN')")
        @Operation(summary = "List all parents")
        public ResponseEntity<List<UserResponse>> listParents() {
                List<UserResponse> parents = userRepository.findAll().stream()
                                .filter(u -> u.getRole() == User.UserRole.PARENT)
                                .map(user -> new UserResponse(
                                                user.getId(),
                                                user.getEmail(),
                                                user.getRole().name(),
                                                user.getName(),
                                                user.getPhone(),
                                                user.getProfilePictureUrl(),
                                                user.getCreatedAt(),
                                                user.getLastLogin()))
                                .collect(Collectors.toList());

                return ResponseEntity.ok(parents);
        }

        @PatchMapping("/{userId}/profile-picture")
        @PreAuthorize("isAuthenticated()")
        @Operation(summary = "Update user profile picture")
        public ResponseEntity<User> updateProfilePicture(
                        @PathVariable UUID userId,
                        @RequestBody UpdateProfilePictureRequest request) {

                User user = userRepository.findById(userId)
                                .orElseThrow(() -> new RuntimeException("User not found"));

                user.setProfilePictureUrl(request.profilePictureUrl());
                userRepository.save(user);

                return ResponseEntity.ok(user);
        }

        // DTOs
        record UserResponse(
                        UUID id,
                        String email,
                        String role,
                        String name,
                        String phone,
                        String profilePictureUrl,
                        java.time.LocalDateTime createdAt,
                        java.time.LocalDateTime lastLogin) {
        }

        record UpdateProfilePictureRequest(String profilePictureUrl) {
        }
}
