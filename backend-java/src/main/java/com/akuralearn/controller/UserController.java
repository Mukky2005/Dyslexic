package com.akuralearn.controller;

import com.akuralearn.model.entity.User;
import com.akuralearn.repository.UserRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

import com.akuralearn.security.JwtService;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Tag(name = "Users", description = "User management endpoints")
public class UserController {

        private final UserRepository userRepository;
        private final JwtService jwtService;

        @GetMapping("/{userId}")
        @Operation(summary = "Get user by ID")
        public ResponseEntity<UserResponse> getUser(@PathVariable UUID userId) {
                var user = userRepository.findById(userId)
                                .orElseThrow(() -> new RuntimeException("User not found"));

                return ResponseEntity.ok(new UserResponse(
                                user.getId(),
                                user.getEmail(),
                                user.getRole().name(),
                                user.getName(),
                                user.getCreatedAt(),
                                user.getLastLogin()));
        }

        @PostMapping("/setup-profile")
        @Operation(summary = "Initial setup for user profile and role linking")
        public ResponseEntity<?> setupProfile(@RequestBody SetupRequest request,
                        @RequestHeader("Authorization") String token) {

                String jwt = token.substring(7); // Remove "Bearer "
                String email = jwtService.extractEmail(jwt);

                var user = userRepository.findByEmail(email)
                                .orElseThrow(() -> new RuntimeException("User not found"));

                // Update Role
                try {
                        user.setRole(com.akuralearn.model.entity.User.UserRole.valueOf(request.role()));
                } catch (IllegalArgumentException e) {
                        return ResponseEntity.badRequest().body(Map.of("error", "Invalid role"));
                }

                // Create Profile based on role
                switch (user.getRole()) {
                        case STUDENT -> {
                                var profile = com.akuralearn.model.entity.StudentProfile.builder()
                                                .user(user)
                                                .linkedParentEmail(request.linkEmail())
                                                .linkedParentName(request.linkName())
                                                .createdAt(java.time.LocalDateTime.now())
                                                .build();
                                user.setStudentProfile(profile);
                        }
                        case PARENT -> {
                                var profile = com.akuralearn.model.entity.ParentProfile.builder()
                                                .user(user)
                                                .linkedWardEmail(request.linkEmail())
                                                .createdAt(java.time.LocalDateTime.now())
                                                .build();
                                user.setParentProfile(profile);
                        }
                        case TEACHER -> {
                                var profile = com.akuralearn.model.entity.TeacherProfile.builder()
                                                .user(user)
                                                .organizationName(request.organization())
                                                .createdAt(java.time.LocalDateTime.now())
                                                .build();
                                user.setTeacherProfile(profile);
                        }
                }

                userRepository.save(user);

                return ResponseEntity.ok(Map.of("message", "Profile setup successfully"));
        }

        record SetupRequest(
                        String role,
                        String linkEmail,
                        String linkName,
                        String organization) {
        }

        @GetMapping("/students")
        @Operation(summary = "List all students")
        public ResponseEntity<java.util.List<UserResponse>> listStudents() {
                var students = userRepository.findAll().stream()
                                .filter(u -> u.getRole() == com.akuralearn.model.entity.User.UserRole.STUDENT)
                                .map(user -> new UserResponse(
                                                user.getId(),
                                                user.getEmail(),
                                                user.getRole().name(),
                                                user.getName(),
                                                user.getCreatedAt(),
                                                user.getLastLogin()))
                                .toList();
                return ResponseEntity.ok(students);
        }

        record UserResponse(
                        UUID id,
                        String email,
                        String role,
                        String name,
                        java.time.LocalDateTime createdAt,
                        java.time.LocalDateTime lastLogin) {
        }
}
