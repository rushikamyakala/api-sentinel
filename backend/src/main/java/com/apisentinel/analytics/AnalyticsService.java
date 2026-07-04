package com.apisentinel.analytics;

import com.apisentinel.dto.response.AnalyticsResponse;
import com.apisentinel.dto.response.TimeSeriesPoint;
import com.apisentinel.entity.Api;
import com.apisentinel.entity.ResponseHistory;

import com.apisentinel.enums.ErrorType;
import com.apisentinel.exception.ResourceNotFoundException;
import com.apisentinel.repository.ApiRepository;
import com.apisentinel.repository.ResponseHistoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AnalyticsService {

    private final ApiRepository apiRepository;
    private final ResponseHistoryRepository responseHistoryRepository;

    @Transactional(readOnly = true)
    @Cacheable(value = "analytics", key = "#apiId + '-' + #userId")
    public AnalyticsResponse getAnalytics(Long apiId, Long userId) {
        Api api = apiRepository.findByIdAndUserId(apiId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("API", apiId));

        Instant now = Instant.now();
        Instant dayAgo = now.minus(1, ChronoUnit.DAYS);
        Instant weekAgo = now.minus(7, ChronoUnit.DAYS);
        Instant monthAgo = now.minus(30, ChronoUnit.DAYS);

        double dailyUptime = computeUptime(apiId, dayAgo);
        double weeklyUptime = computeUptime(apiId, weekAgo);
        double monthlyUptime = computeUptime(apiId, monthAgo);

        Double avgResponseTime = responseHistoryRepository.avgResponseTime(apiId, weekAgo);
        Long minResponseTime = responseHistoryRepository.minResponseTime(apiId, weekAgo);
        Long maxResponseTime = responseHistoryRepository.maxResponseTime(apiId, weekAgo);

        List<ResponseHistory> weekHistory = responseHistoryRepository
                .findByApiIdAndCheckedAtBetweenOrderByCheckedAtAsc(apiId, weekAgo, now);

        Map<String, Long> errorDist = weekHistory.stream()
                .filter(h -> !h.isHealthy() && h.getErrorType() != null && h.getErrorType() != ErrorType.NONE)
                .collect(Collectors.groupingBy(h -> h.getErrorType().name(), Collectors.counting()));

        long totalDowntimeMinutes = computeDowntimeMinutes(weekHistory);
        double mtbf = computeMTBF(weekHistory);
        double mttr = computeMTTR(weekHistory);

        return AnalyticsResponse.builder()
                .apiId(apiId)
                .apiName(api.getName())
                .dailyUptime(dailyUptime)
                .weeklyUptime(weeklyUptime)
                .monthlyUptime(monthlyUptime)
                .avgResponseTime(avgResponseTime != null ? avgResponseTime : 0.0)
                .minResponseTime(minResponseTime != null ? minResponseTime : 0L)
                .maxResponseTime(maxResponseTime != null ? maxResponseTime : 0L)
                .availabilityPercentage(weeklyUptime)
                .errorDistribution(errorDist)
                .totalDowntimeMinutes(totalDowntimeMinutes)
                .meanTimeBetweenFailures(mtbf)
                .meanTimeToRecovery(mttr)
                .responseTimeSeries(buildResponseTimeSeries(weekHistory))
                .availabilitySeries(buildAvailabilitySeries(weekHistory))
                .build();
    }

    private double computeUptime(Long apiId, Instant from) {
        Long total = responseHistoryRepository.countChecks(apiId, from);
        Long healthy = responseHistoryRepository.countHealthyChecks(apiId, from);
        if (total == null || total == 0) return 100.0;
        return healthy != null ? (double) healthy / total * 100.0 : 0.0;
    }

    private long computeDowntimeMinutes(List<ResponseHistory> history) {
        long downtime = 0;
        Instant downStart = null;
        for (ResponseHistory h : history) {
            if (!h.isHealthy() && downStart == null) downStart = h.getCheckedAt();
            else if (h.isHealthy() && downStart != null) {
                downtime += ChronoUnit.MINUTES.between(downStart, h.getCheckedAt());
                downStart = null;
            }
        }
        if (downStart != null) downtime += ChronoUnit.MINUTES.between(downStart, Instant.now());
        return downtime;
    }

    private double computeMTBF(List<ResponseHistory> history) {
        List<Instant> failureStarts = new ArrayList<>();
        boolean wasHealthy = true;
        for (ResponseHistory h : history) {
            if (!h.isHealthy() && wasHealthy) failureStarts.add(h.getCheckedAt());
            wasHealthy = h.isHealthy();
        }
        if (failureStarts.size() < 2) return 0.0;
        long totalMinutes = ChronoUnit.MINUTES.between(failureStarts.get(0), failureStarts.get(failureStarts.size() - 1));
        return (double) totalMinutes / (failureStarts.size() - 1);
    }

    private double computeMTTR(List<ResponseHistory> history) {
        List<Long> recoveryTimes = new ArrayList<>();
        Instant downStart = null;
        for (ResponseHistory h : history) {
            if (!h.isHealthy() && downStart == null) downStart = h.getCheckedAt();
            else if (h.isHealthy() && downStart != null) {
                recoveryTimes.add(ChronoUnit.MINUTES.between(downStart, h.getCheckedAt()));
                downStart = null;
            }
        }
        return recoveryTimes.stream().mapToLong(Long::longValue).average().orElse(0.0);
    }

    private List<TimeSeriesPoint> buildResponseTimeSeries(List<ResponseHistory> history) {
        return history.stream()
                .filter(h -> h.getResponseTime() != null)
                .map(h -> new TimeSeriesPoint(h.getCheckedAt(), (double) h.getResponseTime(), null))
                .collect(Collectors.toList());
    }

    private List<TimeSeriesPoint> buildAvailabilitySeries(List<ResponseHistory> history) {
        return history.stream()
                .map(h -> new TimeSeriesPoint(h.getCheckedAt(), h.isHealthy() ? 1.0 : 0.0, null))
                .collect(Collectors.toList());
    }
}
