package com.apisentinel.dto.websocket;

import com.apisentinel.enums.ApiStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MonitoringUpdate {

    private Long apiId;
    private String apiName;
    private ApiStatus status;
    private Long responseTime;
    private String checkedAt;
}