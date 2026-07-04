package com.apisentinel.service.impl;

import com.apisentinel.dto.response.AlertResponse;
import com.apisentinel.dto.response.ApiResponse;
import com.apisentinel.dto.response.DashboardResponse;
import com.apisentinel.entity.Alert;
import com.apisentinel.entity.User;
import com.apisentinel.enums.AlertStatus;
import com.apisentinel.enums.ApiStatus;
import com.apisentinel.exception.ResourceNotFoundException;
import com.apisentinel.repository.AlertRepository;
import com.apisentinel.repository.ApiRepository;
import com.apisentinel.repository.ResponseHistoryRepository;
import com.apisentinel.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class DashboardService {

    private final ApiRepository apiRepository;
    private final AlertRepository alertRepository;
    private final ResponseHistoryRepository responseHistoryRepository;
    private final UserRepository userRepository;
    private final ApiService apiService;

    @Transactional(readOnly = true)
    @Cacheable(value = "dashboard", key = "#userId")
    public DashboardResponse getDashboard(Long userId) {
        long total = apiRepository.countActiveByUserId(userId);
        long healthy = apiRepository.countHealthyByUserId(userId);
        long down = apiRepository.countDownByUserId(userId);
        long paused = apiRepository.findByUserIdAndLastStatus(userId, ApiStatus.PAUSED).size();
        Double avgRt = apiRepository.avgResponseTimeByUserId(userId);
        long openAlerts = alertRepository.countOpenAlertsByUserId(userId);
        long todayFails = responseHistoryRepository.countFailuresByUserId(
                userId, Instant.now().minus(24, ChronoUnit.HOURS));

        double availability = total > 0 ? ((double) healthy / total * 100.0) : 100.0;

        List<ApiResponse> topSlow = apiRepository
                .findTopSlowApis(userId, PageRequest.of(0, 5))
                .stream().map(apiService::toResponse).collect(Collectors.toList());

        List<ApiResponse> topFailed = apiRepository
                .findTopFailedApis(userId, PageRequest.of(0, 5))
                .stream().map(apiService::toResponse).collect(Collectors.toList());

        List<AlertResponse> recentAlerts = alertRepository
                .findByUserIdAndStatus(userId, AlertStatus.OPEN, PageRequest.of(0, 10))
                .stream().map(this::toAlertResponse).collect(Collectors.toList());

        return DashboardResponse.builder()
                .totalApis(total)
                .healthyApis(healthy)
                .failedApis(down)
                .pausedApis(paused)
                .availabilityPercentage(Math.round(availability * 100.0) / 100.0)
                .averageResponseTime(avgRt != null ? Math.round(avgRt * 10.0) / 10.0 : 0.0)
                .openAlerts(openAlerts)
                .todayFailures(todayFails)
                .topSlowApis(topSlow)
                .topFailedApis(topFailed)
                .recentAlerts(recentAlerts)
                .build();
    }

    private AlertResponse toAlertResponse(Alert a) {
        return AlertResponse.builder()
                .id(a.getId())
                .apiId(a.getApi().getId())
                .apiName(a.getApi().getName())
                .alertType(a.getAlertType())
                .severity(a.getSeverity())
                .status(a.getStatus())
                .title(a.getTitle())
                .message(a.getMessage())
                .thresholdValue(a.getThresholdValue())
                .actualValue(a.getActualValue())
                .acknowledgedAt(a.getAcknowledgedAt())
                .resolvedAt(a.getResolvedAt())
                .acknowledgedBy(a.getAcknowledgedBy() != null ? a.getAcknowledgedBy().getUsername() : null)
                .createdAt(a.getCreatedAt())
                .build();
    }
}
