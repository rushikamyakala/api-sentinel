package com.apisentinel.monitoring;

import com.apisentinel.entity.Api;
import com.apisentinel.enums.ApiStatus;
import com.apisentinel.enums.AuthType;
import com.apisentinel.enums.ErrorType;
import com.apisentinel.enums.HttpMethodType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class)
class ApiHealthCheckerTest {

    @InjectMocks
    private ApiHealthChecker checker;

    private Api buildApi(String url) {
        return Api.builder()
                .id(1L)
                .url(url)
                .method(HttpMethodType.GET)
                .authType(AuthType.NONE)
                .timeoutMs(5000)
                .checkIntervalMs(60000)
                .expectedStatusCode(200)
                .build();
    }

    @Test
    void check_ShouldReturnDown_WhenUnknownHost() {
        Api api = buildApi("http://this-domain-does-not-exist-xyz-9999.com/api");
        MonitoringResult result = checker.check(api);

        assertThat(result.isHealthy()).isFalse();
        assertThat(result.getStatus()).isEqualTo(ApiStatus.DOWN);
        assertThat(result.getErrorType()).isIn(ErrorType.DNS_FAILURE, ErrorType.UNKNOWN_HOST, ErrorType.CONNECTION_FAILURE, ErrorType.TIMEOUT);
    }

    @Test
    void monitoringResult_healthy_ShouldHaveCorrectFields() {
        MonitoringResult result = MonitoringResult.healthy(1L, 200, 123L);
        assertThat(result.isHealthy()).isTrue();
        assertThat(result.getStatus()).isEqualTo(ApiStatus.HEALTHY);
        assertThat(result.getStatusCode()).isEqualTo(200);
        assertThat(result.getResponseTimeMs()).isEqualTo(123L);
    }

    @Test
    void monitoringResult_failed_ShouldHaveCorrectFields() {
        MonitoringResult result = MonitoringResult.failed(1L, ErrorType.TIMEOUT, "timed out");
        assertThat(result.isHealthy()).isFalse();
        assertThat(result.getStatus()).isEqualTo(ApiStatus.DOWN);
        assertThat(result.getErrorType()).isEqualTo(ErrorType.TIMEOUT);
        assertThat(result.getErrorMessage()).isEqualTo("timed out");
    }
}
