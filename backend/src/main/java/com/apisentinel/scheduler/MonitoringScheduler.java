package com.apisentinel.scheduler;

import com.apisentinel.entity.Api;
import com.apisentinel.monitoring.ApiHealthChecker;
import com.apisentinel.monitoring.MonitoringResult;
import com.apisentinel.monitoring.MonitoringService;
import com.apisentinel.repository.ApiRepository;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

@Component
@Slf4j
@RequiredArgsConstructor
public class MonitoringScheduler {

    private final ApiRepository apiRepository;
    private final ApiHealthChecker apiHealthChecker;
    private final MonitoringService monitoringService;
    private final ThreadPoolExecutor monitoringExecutor;

    @Scheduled(fixedDelayString = "${app.monitoring.scheduler-interval:30000}")
    public void runChecks() {
        List<Api> apis = apiRepository.findAllActiveForMonitoring();
        if (apis.isEmpty()) {
            log.debug("No active APIs to monitor.");
            return;
        }
        log.info("Starting monitoring cycle for {} APIs", apis.size());
        long start = System.currentTimeMillis();

        List<Future<MonitoringResult>> futures = new ArrayList<>();
        for (Api api : apis) {
            Future<MonitoringResult> future = monitoringExecutor.submit(() -> {
                try {
                    return apiHealthChecker.check(api);
                } catch (Exception e) {
                    log.error("Unexpected error checking API id={}: {}", api.getId(), e.getMessage());
                    return MonitoringResult.failed(api.getId(),
                            com.apisentinel.enums.ErrorType.UNKNOWN_HOST, e.getMessage());
                }
            });
            futures.add(future);
        }

        for (int i = 0; i < futures.size(); i++) {
            Api api = apis.get(i);
            try {
                MonitoringResult result = futures.get(i).get(30, TimeUnit.SECONDS);
                monitoringService.processResult(result);
            } catch (TimeoutException e) {
                log.warn("Monitoring timeout for API id={}", api.getId());
                futures.get(i).cancel(true);
                monitoringService.processResult(MonitoringResult.failed(api.getId(),
                        com.apisentinel.enums.ErrorType.TIMEOUT, "Check timed out"));
            } catch (Exception e) {
                log.error("Failed to process result for API id={}: {}", api.getId(), e.getMessage());
            }
        }

        log.info("Monitoring cycle done: {} APIs in {}ms", apis.size(), System.currentTimeMillis() - start);
    }

    @PreDestroy
    public void shutdown() {
        log.info("Shutting down monitoring executor...");
        monitoringExecutor.shutdown();
        try {
            if (!monitoringExecutor.awaitTermination(30, TimeUnit.SECONDS)) {
                monitoringExecutor.shutdownNow();
            }
        } catch (InterruptedException e) {
            monitoringExecutor.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}
