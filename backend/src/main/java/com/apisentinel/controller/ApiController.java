package com.apisentinel.controller;

import com.apisentinel.dto.request.ApiRequest;
import com.apisentinel.dto.response.ApiResponse;
import com.apisentinel.dto.response.ApiResult;
import com.apisentinel.service.impl.ApiService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/apis")
@RequiredArgsConstructor
@Tag(name = "API Management", description = "Create, update, delete and manage monitored APIs")
public class ApiController {

    private final ApiService apiService;

    @PostMapping
    @Operation(summary = "Register a new API for monitoring")
    public ResponseEntity<ApiResult<ApiResponse>> create(@Valid @RequestBody ApiRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResult.success("API created", apiService.createApi(request)));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an API configuration")
    public ResponseEntity<ApiResult<ApiResponse>> update(@PathVariable Long id,
                                                          @Valid @RequestBody ApiRequest request) {
        return ResponseEntity.ok(ApiResult.success("API updated", apiService.updateApi(id, request)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete an API")
    public ResponseEntity<ApiResult<Void>> delete(@PathVariable Long id) {
        apiService.deleteApi(id);
        return ResponseEntity.ok(ApiResult.success("API deleted", null));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get API by ID")
    public ResponseEntity<ApiResult<ApiResponse>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResult.success(apiService.getApi(id)));
    }

    @GetMapping
@Operation(summary = "Get all APIs with search and filters")
public ResponseEntity<ApiResult<Page<ApiResponse>>> getAll(
        @RequestParam(required = false) String name,
        @RequestParam(required = false) String status,
        @RequestParam(required = false) String method,
        @PageableDefault(size = 20) Pageable pageable) {

    return ResponseEntity.ok(
            ApiResult.success(
                    apiService.getApis(name, status, method, pageable)
            )
    );
}

    @GetMapping("/active")
    @Operation(summary = "Get all active APIs")
    public ResponseEntity<ApiResult<List<ApiResponse>>> getActive() {
        return ResponseEntity.ok(ApiResult.success(apiService.getAllActiveApis()));
    }

    @PatchMapping("/{id}/pause")
    @Operation(summary = "Pause monitoring for an API")
    public ResponseEntity<ApiResult<ApiResponse>> pause(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResult.success("Monitoring paused", apiService.pauseMonitoring(id)));
    }

    @PatchMapping("/{id}/resume")
    @Operation(summary = "Resume monitoring for an API")
    public ResponseEntity<ApiResult<ApiResponse>> resume(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResult.success("Monitoring resumed", apiService.resumeMonitoring(id)));
    }
}
