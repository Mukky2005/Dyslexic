package com.akuralearn.controller;

import com.akuralearn.model.dto.*;
import com.akuralearn.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Email/Password authentication endpoints (Google OAuth removed)")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register/teacher")
    @Operation(summary = "Register new teacher account")
    public ResponseEntity<AuthResponse> registerTeacher(@Valid @RequestBody TeacherRegisterRequest request) {
        return ResponseEntity.ok(authService.registerTeacher(request));
    }

    @PostMapping("/register/parent")
    @Operation(summary = "Register new parent account and link to existing student")
    public ResponseEntity<AuthResponse> registerParent(@Valid @RequestBody ParentRegisterRequest request) {
        return ResponseEntity.ok(authService.registerParent(request));
    }

    @PostMapping("/register/student")
    @Operation(summary = "Register new student account with optional parent setup")
    public ResponseEntity<AuthResponse> registerStudent(@Valid @RequestBody StudentRegisterRequest request) {
        return ResponseEntity.ok(authService.registerStudent(request));
    }

    @PostMapping("/login")
    @Operation(summary = "Login with email and password")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @GetMapping("/health")
    @Operation(summary = "Health check")
    public ResponseEntity<HealthResponse> health() {
        return ResponseEntity.ok(new HealthResponse(
                "healthy",
                java.time.LocalDateTime.now().toString(),
                "2.0.0"));
    }

    record HealthResponse(String status, String timestamp, String version) {
    }
}
