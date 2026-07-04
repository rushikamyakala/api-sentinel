package com.apisentinel.service.impl;

import com.apisentinel.dto.response.AlertResponse;
import com.apisentinel.entity.Alert;
import com.apisentinel.entity.User;
import com.apisentinel.enums.AlertStatus;
import com.apisentinel.exception.ResourceNotFoundException;
import com.apisentinel.repository.AlertRepository;
import com.apisentinel.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@RequiredArgsConstructor
@Slf4j
public class AlertService {

    private final AlertRepository alertRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public Page<AlertResponse> getAlerts(Pageable pageable) {
        Long userId = getCurrentUser().getId();
        return alertRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable)
                .map(this::toResponse);
    }

    @Transactional
    public AlertResponse acknowledgeAlert(Long alertId) {
        User user = getCurrentUser();
        Alert alert = alertRepository.findById(alertId)
                .filter(a -> a.getUser().getId().equals(user.getId()))
                .orElseThrow(() -> new ResourceNotFoundException("Alert", alertId));

        if (alert.getStatus() != AlertStatus.OPEN) {
            throw new IllegalArgumentException("Only OPEN alerts can be acknowledged");
        }
        alert.setStatus(AlertStatus.ACKNOWLEDGED);
        alert.setAcknowledgedAt(Instant.now());
        alert.setAcknowledgedBy(user);
        return toResponse(alertRepository.save(alert));
    }

    @Transactional
    public AlertResponse resolveAlert(Long alertId) {
        User user = getCurrentUser();
        Alert alert = alertRepository.findById(alertId)
                .filter(a -> a.getUser().getId().equals(user.getId()))
                .orElseThrow(() -> new ResourceNotFoundException("Alert", alertId));

        alert.setStatus(AlertStatus.RESOLVED);
        alert.setResolvedAt(Instant.now());
        return toResponse(alertRepository.save(alert));
    }

    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmailWithRoles(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private AlertResponse toResponse(Alert a) {
        return AlertResponse.builder()
                .id(a.getId())
                .apiId(a.getApi().getId())
                .apiName(a.getApi().getName())
                .alertType(a.getAlertType())
                .severity(a.getSeverity())
                .status(a.getStatus())
                .title(a.getTitle())
                .message(a.getMessage())
                .thresholdValue(a.getThresholdValue())
                .actualValue(a.getActualValue())
                .acknowledgedAt(a.getAcknowledgedAt())
                .resolvedAt(a.getResolvedAt())
                .acknowledgedBy(a.getAcknowledgedBy() != null ? a.getAcknowledgedBy().getUsername() : null)
                .createdAt(a.getCreatedAt())
                .build();
    }
}
