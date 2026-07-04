package com.apisentinel.dto.response;

import com.apisentinel.enums.ApiStatus;
import com.apisentinel.enums.AuthType;
import com.apisentinel.enums.HttpMethodType;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;

@Data
@Builder
public class ApiResponse {
    private Long id;
    private String name;
    private String url;
    private HttpMethodType method;
    private Map<String, String> headers;
    private String requestBody;
    private AuthType authType;
    private Integer timeoutMs;
    private Integer checkIntervalMs;
    private boolean isActive;
    private boolean isMonitoringPaused;
    private Integer expectedStatusCode;
    private String description;
    private Instant lastCheckedAt;
    private ApiStatus lastStatus;
    private Long lastResponseTime;
    private BigDecimal uptimePercentage;
    private EnvironmentResponse environment;
    private List<ApiTagResponse> tags;
    private Instant createdAt;
    private Instant updatedAt;
}
