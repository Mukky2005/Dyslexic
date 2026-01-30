package com.akuralearn.model.dto;

import java.util.UUID;

public record AuthResponse(
        String message,
        UserInfo user,
        String token) {
    public record UserInfo(
            UUID id,
            String email,
            String role,
            String name) {
    }
}
