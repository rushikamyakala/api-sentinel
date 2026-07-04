package com.apisentinel.monitoring;

import com.apisentinel.entity.Api;
import com.apisentinel.enums.ApiStatus;
import com.apisentinel.enums.ErrorType;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;

import java.io.IOException;
import java.net.*;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;

@Component
@Slf4j
public class ApiHealthChecker {
private final Counter successCounter;
private final Counter failureCounter;
private final Timer responseTimer;

public ApiHealthChecker(MeterRegistry registry) {
    this.successCounter = registry.counter("api_sentinel_success_total");
    this.failureCounter = registry.counter("api_sentinel_failure_total");
    this.responseTimer = registry.timer("api_sentinel_response_time");
}
    /**
     * Performs a single health check for the given API.
     * Measures response time, handles all error types.
     */
    public MonitoringResult check(Api api) {
        int maxRetries = 2;
        MonitoringResult lastResult = null;

        for (int attempt = 0; attempt <= maxRetries; attempt++) {
            lastResult = performCheck(api, attempt);
            if (lastResult.isHealthy()) {
                return lastResult;
            }
            if (attempt < maxRetries) {
                try {
                    Thread.sleep(1000L * (attempt + 1));
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }

        return lastResult;
    }

    private MonitoringResult performCheck(Api api, int retryCount) {
        Instant start = Instant.now();

        try {
            HttpClient client = HttpClient.newBuilder()
                    .connectTimeout(Duration.ofMillis(api.getTimeoutMs()))
                    .followRedirects(HttpClient.Redirect.NORMAL)
                    .build();

            HttpRequest.Builder requestBuilder = HttpRequest.newBuilder()
                    .uri(URI.create(api.getUrl()))
                    .timeout(Duration.ofMillis(api.getTimeoutMs()));

            // Add custom headers
            applyHeaders(api, requestBuilder);

            // Set HTTP method and body
            applyMethod(api, requestBuilder);

            HttpResponse<String> response = client.send(requestBuilder.build(),
                    HttpResponse.BodyHandlers.ofString());

            long responseTime = Duration.between(start, Instant.now()).toMillis();
            responseTimer.record(Duration.ofMillis(responseTime));
            int statusCode = response.statusCode();
            int expected = api.getExpectedStatusCode() != null ? api.getExpectedStatusCode() : 200;

            MonitoringResult result;
            if (statusCode == expected || (expected == 200 && statusCode >= 200 && statusCode < 300)) {
    result = MonitoringResult.healthy(api.getId(), statusCode, responseTime);
}
else if (statusCode >= 500) {
                result = MonitoringResult.builder()
                        .apiId(api.getId())
                        .healthy(false)
                        .status(ApiStatus.DOWN)
                        .statusCode(statusCode)
                        .responseTimeMs(responseTime)
                        .errorType(ErrorType.HTTP_ERROR)
                        .errorMessage("Server error: HTTP " + statusCode)
                        .retryCount(retryCount)
                        .build();
            } else {
                result = MonitoringResult.builder()
                        .apiId(api.getId())
                        .healthy(false)
                        .status(ApiStatus.DEGRADED)
                        .statusCode(statusCode)
                        .responseTimeMs(responseTime)
                        .errorType(ErrorType.HTTP_ERROR)
                        .errorMessage("Unexpected status: HTTP " + statusCode + " (expected " + expected + ")")
                        .retryCount(retryCount)
                        .build();
            }

            // Mark slow response
            if (responseTime > 3000 && result.isHealthy()) {
                result.setStatus(ApiStatus.DEGRADED);
                result.setHealthy(false);
            }

            result.setRetryCount(retryCount);
            if (result.isHealthy()) {
    successCounter.increment();
} else {
    failureCounter.increment();
}
            return result;

        } catch (java.net.http.HttpTimeoutException e) {
            long elapsed = Duration.between(start, Instant.now()).toMillis();
            return MonitoringResult.builder()
                    .apiId(api.getId())
                    .healthy(false)
                    .status(ApiStatus.DOWN)
                    .responseTimeMs(elapsed)
                    .errorType(ErrorType.TIMEOUT)
                    .errorMessage("Request timed out after " + elapsed + "ms")
                    .retryCount(retryCount)
                    .build();

        } catch (UnknownHostException e) {
            return MonitoringResult.builder()
                    .apiId(api.getId())
                    .healthy(false)
                    .status(ApiStatus.DOWN)
                    .errorType(ErrorType.DNS_FAILURE)
                    .errorMessage("DNS resolution failed: " + e.getMessage())
                    .retryCount(retryCount)
                    .build();

        } catch (SocketTimeoutException e) {
            return MonitoringResult.builder()
                    .apiId(api.getId())
                    .healthy(false)
                    .status(ApiStatus.DOWN)
                    .errorType(ErrorType.SOCKET_TIMEOUT)
                    .errorMessage("Socket timeout: " + e.getMessage())
                    .retryCount(retryCount)
                    .build();

        } catch (ConnectException e) {
            return MonitoringResult.builder()
                    .apiId(api.getId())
                    .healthy(false)
                    .status(ApiStatus.DOWN)
                    .errorType(ErrorType.CONNECTION_FAILURE)
                    .errorMessage("Connection refused: " + e.getMessage())
                    .retryCount(retryCount)
                    .build();

        } catch (javax.net.ssl.SSLException e) {
            return MonitoringResult.builder()
                    .apiId(api.getId())
                    .healthy(false)
                    .status(ApiStatus.DOWN)
                    .errorType(ErrorType.SSL_FAILURE)
                    .errorMessage("SSL error: " + e.getMessage())
                    .retryCount(retryCount)
                    .build();

        } catch (IOException | InterruptedException e) {
            if (e instanceof InterruptedException) Thread.currentThread().interrupt();
            return MonitoringResult.builder()
                    .apiId(api.getId())
                    .healthy(false)
                    .status(ApiStatus.DOWN)
                    .errorType(ErrorType.UNKNOWN_HOST)
                    .errorMessage("IO error: " + e.getMessage())
                    .retryCount(retryCount)
                    .build();
        }
    }

    private void applyHeaders(Api api, HttpRequest.Builder builder) {
        if (api.getHeaders() != null && !api.getHeaders().isBlank()) {
            try {
                com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
                Map<?, ?> headers = mapper.readValue(api.getHeaders(), Map.class);
                headers.forEach((k, v) -> builder.header(k.toString(), v.toString()));
            } catch (Exception ignored) {}
        }

        switch (api.getAuthType()) {
            case BEARER -> builder.header("Authorization", "Bearer " + api.getAuthValue());
            case BASIC -> builder.header("Authorization", "Basic " + api.getAuthValue());
            case API_KEY -> builder.header("X-API-Key", api.getAuthValue());
            default -> {}
        }

        builder.header("User-Agent", "API-Sentinel/1.0");
    }

    private void applyMethod(Api api, HttpRequest.Builder builder) {
        String body = api.getRequestBody() != null ? api.getRequestBody() : "";
        switch (api.getMethod()) {
            case GET -> builder.GET();
            case DELETE -> builder.DELETE();
            case HEAD -> builder.method("HEAD", HttpRequest.BodyPublishers.noBody());
            case OPTIONS -> builder.method("OPTIONS", HttpRequest.BodyPublishers.noBody());
            case POST -> builder.POST(HttpRequest.BodyPublishers.ofString(body));
            case PUT -> builder.PUT(HttpRequest.BodyPublishers.ofString(body));
            case PATCH -> builder.method("PATCH", HttpRequest.BodyPublishers.ofString(body));
        }
    }
}
