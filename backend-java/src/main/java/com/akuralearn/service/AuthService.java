package com.akuralearn.service;

import com.akuralearn.model.dto.*;
import com.akuralearn.model.entity.*;
import com.akuralearn.repository.*;
import com.akuralearn.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {

        private final UserRepository userRepository;
        private final StudentProfileRepository studentProfileRepository;
        private final TeacherProfileRepository teacherProfileRepository;
        private final ParentProfileRepository parentProfileRepository;
        private final OrganizationRepository organizationRepository;
        private final ParentStudentLinkRepository parentStudentLinkRepository;
        private final PasswordEncoder passwordEncoder;
        private final JwtService jwtService;
        private final AuthenticationManager authenticationManager;

        @Transactional
        public AuthResponse registerTeacher(TeacherRegisterRequest request) {
                // Check if user exists
                if (userRepository.existsByEmail(request.getEmail())) {
                        throw new RuntimeException("User with this email already exists");
                }

                // Validate organization
                Organization organization = organizationRepository
                                .findById(UUID.fromString(request.getOrganizationId()))
                                .orElseThrow(() -> new RuntimeException("Organization not found"));

                if (organization.getStatus() != Organization.OrganizationStatus.ACTIVE) {
                        throw new RuntimeException("Organization is not active");
                }

                // Check teacher limit (handle null values)
                Integer currentCount = organization.getCurrentTeachersCount();
                Integer maxTeachers = organization.getMaxTeachers();

                if (currentCount == null) {
                        currentCount = 0;
                        organization.setCurrentTeachersCount(0);
                }
                if (maxTeachers == null) {
                        maxTeachers = 15;
                        organization.setMaxTeachers(15);
                }

                if (currentCount >= maxTeachers) {
                        throw new RuntimeException("Organization has reached maximum teacher limit");
                }

                // Create user
                User user = User.builder()
                                .email(request.getEmail())
                                .passwordHash(passwordEncoder.encode(request.getPassword()))
                                .role(User.UserRole.TEACHER)
                                .name(request.getFullName())
                                .phone(request.getPhone())
                                .isActive(true)
                                .build();

                user = userRepository.save(user);

                // Create teacher profile
                TeacherProfile teacherProfile = TeacherProfile.builder()
                                .user(user)
                                .organization(organization)
                                .status(TeacherProfile.TeacherStatus.ACTIVE)
                                .studentCount(0)
                                .maxStudents(15)
                                .createdAt(LocalDateTime.now())
                                .updatedAt(LocalDateTime.now())
                                .build();

                teacherProfileRepository.save(teacherProfile);

                // Update organization teacher count (null-safe)
                organization.setCurrentTeachersCount(currentCount + 1);
                organizationRepository.save(organization);

                // Generate token
                String token = jwtService.generateToken(user.getId(), user.getEmail(), user.getRole().name());

                return new AuthResponse(
                                "Teacher registered successfully",
                                new AuthResponse.UserInfo(user.getId(), user.getEmail(), user.getRole().name(),
                                                user.getName()),
                                token);
        }

        @Transactional
        public AuthResponse registerParent(ParentRegisterRequest request) {
                // Check if user exists
                if (userRepository.existsByEmail(request.getEmail())) {
                        throw new RuntimeException("User with this email already exists");
                }

                // Validate student exists
                User studentUser = userRepository.findByEmail(request.getStudentEmail())
                                .orElseThrow(() -> new RuntimeException("Student with this email not found"));

                if (studentUser.getRole() != User.UserRole.STUDENT) {
                        throw new RuntimeException("Provided email is not a student account");
                }

                StudentProfile studentProfile = studentProfileRepository.findByUser(studentUser)
                                .orElseThrow(() -> new RuntimeException("Student profile not found"));

                // Create parent user
                User parentUser = User.builder()
                                .email(request.getEmail())
                                .passwordHash(passwordEncoder.encode(request.getPassword()))
                                .role(User.UserRole.PARENT)
                                .name(request.getFullName())
                                .phone(request.getPhone())
                                .isActive(true)
                                .build();

                parentUser = userRepository.save(parentUser);

                // Create parent profile
                ParentProfile parentProfile = ParentProfile.builder()
                                .user(parentUser)
                                .parentRoleType(ParentProfile.ParentRoleType
                                                .valueOf(request.getParentRoleType().toUpperCase()))
                                .createdAt(LocalDateTime.now())
                                .updatedAt(LocalDateTime.now())
                                .build();

                parentProfileRepository.save(parentProfile);

                // Link parent to student
                ParentStudentLink link = ParentStudentLink.builder()
                                .parent(parentProfile)
                                .student(studentProfile)
                                .build();

                parentStudentLinkRepository.save(link);

                // Generate token
                String token = jwtService.generateToken(parentUser.getId(), parentUser.getEmail(),
                                parentUser.getRole().name());

                return new AuthResponse(
                                "Parent registered successfully and linked to student",
                                new AuthResponse.UserInfo(parentUser.getId(), parentUser.getEmail(),
                                                parentUser.getRole().name(),
                                                parentUser.getName()),
                                token);
        }

        @Transactional
        public AuthResponse registerStudent(StudentRegisterRequest request) {
                // Check if user exists
                if (userRepository.existsByEmail(request.getEmail())) {
                        throw new RuntimeException("User with this email already exists");
                }

                // Validate teacher
                TeacherProfile teacher = teacherProfileRepository.findById(UUID.fromString(request.getTeacherId()))
                                .orElseThrow(() -> new RuntimeException("Teacher not found"));

                if (teacher.getStatus() != TeacherProfile.TeacherStatus.ACTIVE) {
                        throw new RuntimeException("Teacher is not active");
                }

                // Check teacher student limit
                if (teacher.getStudentCount() >= teacher.getMaxStudents()) {
                        throw new RuntimeException("Teacher has reached maximum student limit");
                }

                // Create student user
                User studentUser = User.builder()
                                .email(request.getEmail())
                                .passwordHash(passwordEncoder.encode(request.getPassword()))
                                .role(User.UserRole.STUDENT)
                                .name(request.getFullName())
                                .isActive(true)
                                .build();

                studentUser = userRepository.save(studentUser);

                // Calculate age from date of birth
                int age = Period.between(request.getDateOfBirth(), LocalDate.now()).getYears();

                // Create student profile
                StudentProfile studentProfile = StudentProfile.builder()
                                .user(studentUser)
                                .teacher(teacher)
                                .organization(teacher.getOrganization())
                                .dateOfBirth(request.getDateOfBirth())
                                .age(age)
                                .studentIdString(generateStudentId())
                                .learningWeeks(0)
                                .consecutiveLearningDays(0)
                                .status(StudentProfile.StudentStatus.ACTIVE)
                                .createdAt(LocalDateTime.now())
                                .updatedAt(LocalDateTime.now())
                                .build();

                studentProfile = studentProfileRepository.save(studentProfile);

                // Update teacher student count
                teacher.setStudentCount(teacher.getStudentCount() + 1);
                teacherProfileRepository.save(teacher);

                // Create parent accounts if provided
                List<ParentProfile> createdParents = new ArrayList<>();
                if (request.getParents() != null && !request.getParents().isEmpty()) {
                        for (StudentRegisterRequest.ParentInfo parentInfo : request.getParents()) {
                                // Check if parent email already exists
                                if (!userRepository.existsByEmail(parentInfo.getEmail())) {
                                        User parentUser = User.builder()
                                                        .email(parentInfo.getEmail())
                                                        .passwordHash(passwordEncoder.encode(parentInfo.getPassword()))
                                                        .role(User.UserRole.PARENT)
                                                        .name(parentInfo.getName())
                                                        .phone(parentInfo.getPhone())
                                                        .isActive(true)
                                                        .build();

                                        parentUser = userRepository.save(parentUser);

                                        ParentProfile parentProfile = ParentProfile.builder()
                                                        .user(parentUser)
                                                        .parentRoleType(
                                                                        ParentProfile.ParentRoleType.valueOf(parentInfo
                                                                                        .getRoleType().toUpperCase()))
                                                        .createdAt(LocalDateTime.now())
                                                        .updatedAt(LocalDateTime.now())
                                                        .build();

                                        parentProfile = parentProfileRepository.save(parentProfile);
                                        createdParents.add(parentProfile);

                                        // Link parent to student
                                        ParentStudentLink link = ParentStudentLink.builder()
                                                        .parent(parentProfile)
                                                        .student(studentProfile)
                                                        .build();

                                        parentStudentLinkRepository.save(link);
                                }
                        }
                }

                // Generate token
                String token = jwtService.generateToken(studentUser.getId(), studentUser.getEmail(),
                                studentUser.getRole().name());

                return new AuthResponse(
                                "Student registered successfully" +
                                                (createdParents.isEmpty() ? ""
                                                                : " with " + createdParents.size()
                                                                                + " parent account(s)"),
                                new AuthResponse.UserInfo(studentUser.getId(), studentUser.getEmail(),
                                                studentUser.getRole().name(),
                                                studentUser.getName()),
                                token);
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

                // Fetch role-specific profile data
                Object teacherProfile = null;
                Object studentProfile = null;
                Object parentProfile = null;

                switch (user.getRole()) {
                        case TEACHER:
                                teacherProfile = teacherProfileRepository.findByUser(user)
                                                .map(tp -> new ProfileDTO(tp.getId(), tp.getOrganization().getId(),
                                                                tp.getOrganization().getName(), tp.getStudentCount()))
                                                .orElse(null);
                                break;
                        case STUDENT:
                                studentProfile = studentProfileRepository.findByUser(user)
                                                .map(sp -> new ProfileDTO(sp.getId(), sp.getTeacher().getId(),
                                                                sp.getUser().getName(), sp.getLearningWeeks()))
                                                .orElse(null);
                                break;
                        case PARENT:
                                parentProfile = parentProfileRepository.findByUser(user)
                                                .map(pp -> new ProfileDTO(pp.getId(), null, pp.getUser().getName(), 0))
                                                .orElse(null);
                                break;
                        default:
                                break;
                }

                return new AuthResponse(
                                "Login successful",
                                new AuthResponse.UserInfo(user.getId(), user.getEmail(), user.getRole().name(),
                                                user.getName()),
                                token,
                                teacherProfile,
                                studentProfile,
                                parentProfile);
        }

        private String generateStudentId() {
                // Generate unique student ID (e.g., STU-2026-XXXXX)
                return "STU-" + LocalDate.now().getYear() + "-" +
                                String.format("%05d", (int) (Math.random() * 100000));
        }

        // Simple DTO for profile data
        record ProfileDTO(UUID id, UUID relatedId, String name, Integer count) {
        }
}
