package com.akuralearn.model.dto;

import com.akuralearn.model.entity.User;

public record RegisterRequest(
        String email,
        String password,
        User.UserRole role,
        String name) {
}
