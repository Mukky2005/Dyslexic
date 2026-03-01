package com.akuralearn.model.dto;

import java.util.UUID;

public record AuthResponse(
                String message,
                UserInfo user,
                String token,
                Object teacherProfile,
                Object studentProfile,
                Object parentProfile) {

        // Constructor without profiles (for backward compatibility)
        public AuthResponse(String message, UserInfo user, String token) {
                this(message, user, token, null, null, null);
        }

        public record UserInfo(
                        UUID id,
                        String email,
                        String role,
                        String name) {
        }
}
