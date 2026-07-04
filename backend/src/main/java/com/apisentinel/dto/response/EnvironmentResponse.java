package com.apisentinel.dto.response;

import lombok.Builder;
import lombok.Data;

import java.time.Instant;

@Data
@Builder
public class EnvironmentResponse {
    private Long id;
    private String name;
    private String description;
    private String color;
    private Instant createdAt;
}
