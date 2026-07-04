package com.apisentinel.dto.response;

import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
@Builder
public class AnalyticsResponse {
    private Long apiId;
    private String apiName;
    private double dailyUptime;
    private double weeklyUptime;
    private double monthlyUptime;
    private double avgResponseTime;
    private Long minResponseTime;
    private Long maxResponseTime;
    private double availabilityPercentage;
    private Map<String, Long> errorDistribution;
    private Long totalDowntimeMinutes;
    private Double meanTimeBetweenFailures;
    private Double meanTimeToRecovery;
    private List<TimeSeriesPoint> responseTimeSeries;
    private List<TimeSeriesPoint> availabilitySeries;
}
