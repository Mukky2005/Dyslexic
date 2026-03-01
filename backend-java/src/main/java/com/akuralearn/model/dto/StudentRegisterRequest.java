package com.akuralearn.model.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

/**
 * DTO for Student Registration with Parent Setup
 */
@Data
public class StudentRegisterRequest {

    @NotBlank(message = "Full name is required")
    private String fullName;

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;

    @NotBlank(message = "Password is required")
    @Size(min = 6, message = "Password must be at least 6 characters")
    private String password;

    @NotNull(message = "Date of birth is required")
    private LocalDate dateOfBirth;

    @NotBlank(message = "Teacher ID is required")
    private String teacherId;

    @NotBlank(message = "Parent structure is required")
    private String parentStructure; // SINGLE_PARENT or BOTH_PARENTS

    @Valid
    private List<ParentInfo> parents;

    @Data
    public static class ParentInfo {
        @NotBlank(message = "Parent name is required")
        private String name;

        @NotBlank(message = "Parent email is required")
        @Email(message = "Invalid parent email format")
        private String email;

        @NotBlank(message = "Parent phone is required")
        @Pattern(regexp = "^[0-9]{10}$", message = "Phone must be 10 digits")
        private String phone;

        @NotBlank(message = "Parent role type is required")
        private String roleType; // FATHER, MOTHER, GUARDIAN

        @NotBlank(message = "Parent password is required")
        @Size(min = 6, message = "Password must be at least 6 characters")
        private String password;
    }
}
