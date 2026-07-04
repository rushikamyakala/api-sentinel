package com.apisentinel.dto.response;

import com.apisentinel.enums.ErrorType;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;

@Data
@Builder
public class ResponseHistoryDto {
    private Long id;
    private Long apiId;
    private Integer statusCode;
    private Long responseTime;
    private boolean isHealthy;
    private ErrorType errorType;
    private String errorMessage;
    private Long dnsLookupTime;
    private Long sslHandshakeTime;
    private Integer retryCount;
    private Instant checkedAt;
}
