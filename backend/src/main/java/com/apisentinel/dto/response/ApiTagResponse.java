package com.apisentinel.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ApiTagResponse {
    private Long id;
    private String name;
    private String color;
}
