package com.apisentinel.controller;

import com.apisentinel.dto.response.AlertResponse;
import com.apisentinel.dto.response.ApiResult;
import com.apisentinel.service.impl.AlertService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/alerts")
@RequiredArgsConstructor
@Tag(name = "Alerts", description = "View and manage alerts")
public class AlertController {

    private final AlertService alertService;

    @GetMapping
    @Operation(summary = "Get all alerts (paginated)")
    public ResponseEntity<ApiResult<Page<AlertResponse>>> getAlerts(
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(ApiResult.success(alertService.getAlerts(pageable)));
    }

    @PatchMapping("/{id}/acknowledge")
    @Operation(summary = "Acknowledge an alert")
    public ResponseEntity<ApiResult<AlertResponse>> acknowledge(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResult.success("Alert acknowledged", alertService.acknowledgeAlert(id)));
    }

    @PatchMapping("/{id}/resolve")
    @Operation(summary = "Resolve an alert")
    public ResponseEntity<ApiResult<AlertResponse>> resolve(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResult.success("Alert resolved", alertService.resolveAlert(id)));
    }
}
