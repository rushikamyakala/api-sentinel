package com.apisentinel.dto.response;

import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.Set;

@Data
@Builder
public class UserResponse {
    private Long id;
    private String username;
    private String email;
    private String firstName;
    private String lastName;
    private String fullName;
    private boolean isActive;
    private Set<String> roles;
    private Instant lastLoginAt;
    private Instant createdAt;
}
