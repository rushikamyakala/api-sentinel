package com.apisentinel.dto.request;

import com.apisentinel.enums.AuthType;
import com.apisentinel.enums.HttpMethodType;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class ApiRequest {

    @NotBlank(message = "API name is required")
    @Size(min = 1, max = 255, message = "Name must be between 1 and 255 characters")
    private String name;

    @NotBlank(message = "URL is required")
    @Pattern(regexp = "^https?://.*", message = "URL must start with http:// or https://")
    private String url;

    private HttpMethodType method = HttpMethodType.GET;

    private Map<String, String> headers;

    private String requestBody;

    private AuthType authType = AuthType.NONE;

    private String authValue;

    @Min(value = 1000, message = "Timeout must be at least 1000ms")
    @Max(value = 60000, message = "Timeout cannot exceed 60000ms")
    private Integer timeoutMs = 10000;

    @Min(value = 10000, message = "Check interval must be at least 10 seconds")
    @Max(value = 3600000, message = "Check interval cannot exceed 1 hour")
    private Integer checkIntervalMs = 60000;

    @Min(value = 100)
    @Max(value = 599)
    private Integer expectedStatusCode = 200;

    @Size(max = 2000, message = "Description cannot exceed 2000 characters")
    private String description;

    private Long environmentId;

    private List<Long> tagIds;
}
