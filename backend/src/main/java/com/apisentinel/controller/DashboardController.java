package com.apisentinel.controller;

import com.apisentinel.dto.response.ApiResult;
import com.apisentinel.dto.response.DashboardResponse;
import com.apisentinel.entity.User;
import com.apisentinel.exception.ResourceNotFoundException;
import com.apisentinel.repository.UserRepository;
import com.apisentinel.service.impl.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/dashboard")
@RequiredArgsConstructor
@Tag(name = "Dashboard", description = "Summary metrics and dashboard data")
public class DashboardController {

    private final DashboardService dashboardService;
    private final UserRepository userRepository;

    @GetMapping
    @Operation(summary = "Get dashboard summary")
    public ResponseEntity<ApiResult<DashboardResponse>> getDashboard() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmailWithRoles(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return ResponseEntity.ok(ApiResult.success(dashboardService.getDashboard(user.getId())));
    }
}
