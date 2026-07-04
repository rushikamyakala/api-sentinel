package com.apisentinel.dto.response;

import com.apisentinel.enums.AlertSeverity;
import com.apisentinel.enums.AlertStatus;
import com.apisentinel.enums.AlertType;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;

@Data
@Builder
public class AlertResponse {
    private Long id;
    private Long apiId;
    private String apiName;
    private AlertType alertType;
    private AlertSeverity severity;
    private AlertStatus status;
    private String title;
    private String message;
    private BigDecimal thresholdValue;
    private BigDecimal actualValue;
    private Instant acknowledgedAt;
    private Instant resolvedAt;
    private String acknowledgedBy;
    private Instant createdAt;
}
