package com.akuralearn.model.dto;

/**
 * Login request DTO using Java 21 record
 */
public record LoginRequest(
        String email,
        String password) {
}
