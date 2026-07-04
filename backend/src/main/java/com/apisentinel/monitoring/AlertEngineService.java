package com.apisentinel.monitoring;

import com.apisentinel.entity.Alert;
import com.apisentinel.entity.Api;
import com.apisentinel.entity.Notification;
import com.apisentinel.enums.*;
import com.apisentinel.repository.AlertRepository;
import com.apisentinel.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class AlertEngineService {

    private static final long HIGH_LATENCY_THRESHOLD_MS = 3000L;

    private final AlertRepository alertRepository;
    private final NotificationRepository notificationRepository;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void evaluate(Api api, MonitoringResult result, ApiStatus previousStatus) {
        if (result.getStatus() == ApiStatus.DOWN) {
            handleApiDown(api, result);
        } else if (result.getStatus() == ApiStatus.HEALTHY || result.getStatus() == ApiStatus.DEGRADED) {
            autoResolveAlerts(api, result);
        }

        if (result.getResponseTimeMs() != null && result.getResponseTimeMs() > HIGH_LATENCY_THRESHOLD_MS) {
            handleHighLatency(api, result);
        }

        if (result.getErrorType() == ErrorType.TIMEOUT) {
            handleTimeout(api, result);
        }
    }

    private void handleApiDown(Api api, MonitoringResult result) {
        Optional<Alert> existing = alertRepository.findOpenAlertByApiAndType(api.getId(), AlertType.API_DOWN);
        if (existing.isPresent()) return; // Already alerted

        Alert alert = Alert.builder()
                .api(api)
                .user(api.getUser())
                .alertType(AlertType.API_DOWN)
                .severity(AlertSeverity.CRITICAL)
                .status(AlertStatus.OPEN)
                .title("API Down: " + api.getName())
                .message(buildDownMessage(api, result))
                .build();

        alert = alertRepository.save(alert);
        createNotification(api, alert, "API_DOWN", "🔴 API Down: " + api.getName(),
                "Your API " + api.getName() + " is currently down. " + result.getErrorMessage());
        log.warn("Alert created: API DOWN for '{}' (id={})", api.getName(), api.getId());
    }

    private void handleHighLatency(Api api, MonitoringResult result) {
        Optional<Alert> existing = alertRepository.findOpenAlertByApiAndType(api.getId(), AlertType.HIGH_LATENCY);
        if (existing.isPresent()) return;

        Alert alert = Alert.builder()
                .api(api)
                .user(api.getUser())
                .alertType(AlertType.HIGH_LATENCY)
                .severity(AlertSeverity.HIGH)
                .status(AlertStatus.OPEN)
                .title("High Latency: " + api.getName())
                .message("Response time " + result.getResponseTimeMs() + "ms exceeds threshold " + HIGH_LATENCY_THRESHOLD_MS + "ms")
                .thresholdValue(BigDecimal.valueOf(HIGH_LATENCY_THRESHOLD_MS))
                .actualValue(BigDecimal.valueOf(result.getResponseTimeMs()))
                .build();

        alertRepository.save(alert);
        log.warn("Alert created: HIGH LATENCY for '{}' ({}ms)", api.getName(), result.getResponseTimeMs());
    }

    private void handleTimeout(Api api, MonitoringResult result) {
        Optional<Alert> existing = alertRepository.findOpenAlertByApiAndType(api.getId(), AlertType.TIMEOUT);
        if (existing.isPresent()) return;

        Alert alert = Alert.builder()
                .api(api)
                .user(api.getUser())
                .alertType(AlertType.TIMEOUT)
                .severity(AlertSeverity.HIGH)
                .status(AlertStatus.OPEN)
                .title("Timeout: " + api.getName())
                .message("API request timed out. " + result.getErrorMessage())
                .build();

        alertRepository.save(alert);
    }

    private void autoResolveAlerts(Api api, MonitoringResult result) {
        alertRepository.findByApiIdAndStatusOrderByCreatedAtDesc(api.getId(), AlertStatus.OPEN)
                .forEach(alert -> {
                    if (alert.getAlertType() == AlertType.API_DOWN
                            || alert.getAlertType() == AlertType.TIMEOUT
                            || alert.getAlertType() == AlertType.CONNECTION_FAILURE) {
                        alert.setStatus(AlertStatus.RESOLVED);
                        alert.setResolvedAt(Instant.now());
                        alertRepository.save(alert);

                        createNotification(api, alert, "API_RECOVERED",
                                "✅ API Recovered: " + api.getName(),
                                api.getName() + " is back online. Response time: " + result.getResponseTimeMs() + "ms");
                        log.info("Alert auto-resolved: API RECOVERED for '{}' (id={})", api.getName(), api.getId());
                    }
                    if (alert.getAlertType() == AlertType.HIGH_LATENCY
                            && result.getResponseTimeMs() != null
                            && result.getResponseTimeMs() <= HIGH_LATENCY_THRESHOLD_MS) {
                        alert.setStatus(AlertStatus.RESOLVED);
                        alert.setResolvedAt(Instant.now());
                        alertRepository.save(alert);
                    }
                });
    }

    private void createNotification(Api api, Alert alert, String type, String title, String message) {
        Notification notification = Notification.builder()
                .user(api.getUser())
                .alert(alert)
                .type(type)
                .title(title)
                .message(message)
                .isRead(false)
                .createdAt(Instant.now())
                .build();
        notificationRepository.save(notification);
    }

    private String buildDownMessage(Api api, MonitoringResult result) {
        StringBuilder sb = new StringBuilder();
        sb.append("API '").append(api.getName()).append("' is unreachable.\n");
        sb.append("URL: ").append(api.getUrl()).append("\n");
        if (result.getErrorType() != null) {
            sb.append("Error type: ").append(result.getErrorType()).append("\n");
        }
        if (result.getErrorMessage() != null) {
            sb.append("Details: ").append(result.getErrorMessage());
        }
        return sb.toString();
    }
}
