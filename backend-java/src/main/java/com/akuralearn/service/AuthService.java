package com.akuralearn.service;

import com.akuralearn.model.dto.AuthResponse;
import com.akuralearn.model.dto.LoginRequest;
import com.akuralearn.model.dto.RegisterRequest;
import com.akuralearn.model.entity.*;
import com.akuralearn.repository.ParentProfileRepository;
import com.akuralearn.repository.StudentProfileRepository;
import com.akuralearn.repository.TeacherProfileRepository;
import com.akuralearn.repository.UserRepository;
import com.akuralearn.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final TeacherProfileRepository teacherProfileRepository;
    private final ParentProfileRepository parentProfileRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        // Check if user exists
        if (userRepository.existsByEmail(request.email())) {
            throw new RuntimeException("User already exists");
        }

        // Create user
        var user = User.builder()
                .email(request.email())
                .passwordHash(passwordEncoder.encode(request.password()))
                .role(request.role())
                .name(request.name())
                .isActive(true)
                .build();

        user = userRepository.save(user);

        // Create role-specific profile
        createRoleProfile(user);

        // Generate token
        String token = jwtService.generateToken(user.getId(), user.getEmail(), user.getRole().name());

        return new AuthResponse(
                "User registered successfully",
                new AuthResponse.UserInfo(user.getId(), user.getEmail(), user.getRole().name(), user.getName()),
                token);
    }

    private void createRoleProfile(User user) {
        switch (user.getRole()) {
            case STUDENT -> {
                var profile = StudentProfile.builder()
                        .user(user)
                        .preferredLanguage("ta")
                        .build();
                studentProfileRepository.save(profile);
            }
            case TEACHER -> {
                var profile = TeacherProfile.builder()
                        .user(user)
                        .createdAt(LocalDateTime.now())
                        .build();
                teacherProfileRepository.save(profile);
            }
            case PARENT -> {
                var profile = ParentProfile.builder()
                        .user(user)
                        .createdAt(LocalDateTime.now())
                        .build();
                parentProfileRepository.save(profile);
            }
        }
    }

    @Transactional
    public User processOAuthPostLogin(String email, String name) {
        var userOptional = userRepository.findByEmail(email);

        if (userOptional.isPresent()) {
            var user = userOptional.get();
            user.setLastLogin(LocalDateTime.now());
            return userRepository.save(user);
        }

        // Create new user
        var user = User.builder()
                .email(email)
                .name(name)
                .role(User.UserRole.STUDENT) // Default role for OAuth users
                .isActive(true)
                .lastLogin(LocalDateTime.now())
                .build();

        user = userRepository.save(user);
        createRoleProfile(user);
        return user;
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password()));

        var user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Update last login
        user.setLastLogin(LocalDateTime.now());
        userRepository.save(user);

        String token = jwtService.generateToken(user.getId(), user.getEmail(), user.getRole().name());

        return new AuthResponse(
                "Login successful",
                new AuthResponse.UserInfo(user.getId(), user.getEmail(), user.getRole().name(), user.getName()),
                token);
    }
}
