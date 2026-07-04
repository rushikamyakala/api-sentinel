package com.apisentinel.controller;

import com.apisentinel.analytics.AnalyticsService;
import com.apisentinel.dto.response.AnalyticsResponse;
import com.apisentinel.dto.response.ApiResult;
import com.apisentinel.entity.User;
import com.apisentinel.exception.ResourceNotFoundException;
import com.apisentinel.repository.UserRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/analytics")
@RequiredArgsConstructor
@Tag(name = "Analytics", description = "API performance and uptime analytics")
public class AnalyticsController {

    private final AnalyticsService analyticsService;
    private final UserRepository userRepository;

    @GetMapping("/apis/{apiId}")
    @Operation(summary = "Get analytics for a specific API")
    public ResponseEntity<ApiResult<AnalyticsResponse>> getApiAnalytics(@PathVariable Long apiId) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmailWithRoles(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return ResponseEntity.ok(ApiResult.success(analyticsService.getAnalytics(apiId, user.getId())));
    }
}
