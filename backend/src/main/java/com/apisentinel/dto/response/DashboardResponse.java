package com.apisentinel.dto.response;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class DashboardResponse {
    private long totalApis;
    private long healthyApis;
    private long failedApis;
    private long pausedApis;
    private double availabilityPercentage;
    private double averageResponseTime;
    private long openAlerts;
    private long todayFailures;
    private List<ApiResponse> topSlowApis;
    private List<ApiResponse> topFailedApis;
    private List<AlertResponse> recentAlerts;
}
