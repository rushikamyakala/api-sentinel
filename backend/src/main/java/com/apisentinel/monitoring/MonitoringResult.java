package com.apisentinel.monitoring;

import com.apisentinel.enums.ApiStatus;
import com.apisentinel.enums.ErrorType;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class MonitoringResult {
    private Long apiId;
    private boolean healthy;
    private ApiStatus status;
    private Integer statusCode;
    private Long responseTimeMs;
    private Long dnsLookupTimeMs;
    private Long sslHandshakeTimeMs;
    private ErrorType errorType;
    private String errorMessage;
    private int retryCount;

    public static MonitoringResult healthy(Long apiId, int statusCode, long responseTimeMs) {
        return MonitoringResult.builder()
                .apiId(apiId)
                .healthy(true)
                .status(ApiStatus.HEALTHY)
                .statusCode(statusCode)
                .responseTimeMs(responseTimeMs)
                .errorType(ErrorType.NONE)
                .retryCount(0)
                .build();
    }

    public static MonitoringResult degraded(Long apiId, int statusCode, long responseTimeMs) {
        return MonitoringResult.builder()
                .apiId(apiId)
                .healthy(false)
                .status(ApiStatus.DEGRADED)
                .statusCode(statusCode)
                .responseTimeMs(responseTimeMs)
                .errorType(ErrorType.HTTP_ERROR)
                .build();
    }

    public static MonitoringResult failed(Long apiId, ErrorType errorType, String errorMessage) {
        return MonitoringResult.builder()
                .apiId(apiId)
                .healthy(false)
                .status(ApiStatus.DOWN)
                .errorType(errorType)
                .errorMessage(errorMessage)
                .build();
    }
}
