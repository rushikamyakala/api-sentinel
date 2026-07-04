package com.apisentinel.monitoring;

import com.apisentinel.entity.Api;
import com.apisentinel.entity.ResponseHistory;
import com.apisentinel.enums.ApiStatus;
import com.apisentinel.repository.ApiRepository;
import com.apisentinel.repository.ResponseHistoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.apisentinel.dto.websocket.MonitoringUpdate;
import com.apisentinel.service.WebSocketService;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
@RequiredArgsConstructor
@Slf4j
public class MonitoringService {

    private final ApiRepository apiRepository;
private final ResponseHistoryRepository responseHistoryRepository;
private final AlertEngineService alertEngineService;
private final com.apisentinel.service.EmailService emailService;
private final WebSocketService webSocketService;

    @Transactional
    @CacheEvict(value = {"dashboard", "api-status", "analytics"}, allEntries = true)
    public void processResult(MonitoringResult result) {
        Api api = apiRepository.findById(result.getApiId()).orElse(null);
        if (api == null) {
            log.warn("API not found for result processing: id={}", result.getApiId());
            return;
        }

        // Save response history
        ResponseHistory history = ResponseHistory.builder()
                .api(api)
                .statusCode(result.getStatusCode())
                .responseTime(result.getResponseTimeMs())
                .isHealthy(result.isHealthy())
                .errorType(result.getErrorType())
                .errorMessage(result.getErrorMessage())
                .dnsLookupTime(result.getDnsLookupTimeMs())
                .sslHandshakeTime(result.getSslHandshakeTimeMs())
                .retryCount(result.getRetryCount())
                .checkedAt(Instant.now())
                .build();

        responseHistoryRepository.save(history);

        // Update API status
        ApiStatus previousStatus = api.getLastStatus();
        api.setLastStatus(result.getStatus());
        api.setLastCheckedAt(Instant.now());

        if (result.getResponseTimeMs() != null) {
            api.setLastResponseTime(result.getResponseTimeMs());
        }

        // Recalculate uptime over last 24h
        updateUptimePercentage(api);

        apiRepository.save(api);
        webSocketService.sendMonitoringUpdate(
        MonitoringUpdate.builder()
                .apiId(api.getId())
                .apiName(api.getName())
                .status(api.getLastStatus())
                .responseTime(api.getLastResponseTime())
                .checkedAt(Instant.now().toString())
                .build()
);

        // Trigger alert engine
        alertEngineService.evaluate(api, result, previousStatus);
        if (!result.isHealthy()) {
    try {
        emailService.sendApiDownAlert(
    api.getUser().getEmail(),
    api.getName(),
    api.getUrl(),
    result.getErrorMessage()
);
    } catch (Exception ex) {
        log.error("Failed to send email alert: {}", ex.getMessage());
    }
}

        log.debug("Processed check result for API '{}' (id={}): status={}, responseTime={}ms",
                api.getName(), api.getId(), result.getStatus(), result.getResponseTimeMs());
    }

    private void updateUptimePercentage(Api api) {
        Instant from = Instant.now().minus(24, ChronoUnit.HOURS);
        Long total = responseHistoryRepository.countChecks(api.getId(), from);
        Long healthy = responseHistoryRepository.countHealthyChecks(api.getId(), from);

        if (total != null && total > 0 && healthy != null) {
            double uptime = (double) healthy / total * 100.0;
            api.setUptimePercentage(BigDecimal.valueOf(uptime).setScale(2, RoundingMode.HALF_UP));
        }
    }
}
