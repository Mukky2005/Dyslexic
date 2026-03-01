package com.akuralearn.model.dto;

import lombok.Builder;
import lombok.Data;

import java.util.UUID;

@Data
@Builder
public class TeacherPublicDTO {
    private String id; // Teacher ID is typically the User ID or TeacherProfile ID, but for
                       // registration we need identifying info.
                       // Ideally, we link students to TeacherProfiles.
                       // Let's use TeacherProfile ID as the value.
    private String fullName;
}
