package com.apisentinel.service.impl;

import com.apisentinel.dto.response.ResponseHistoryDto;
import com.apisentinel.entity.ResponseHistory;
import com.apisentinel.entity.User;
import com.apisentinel.exception.ResourceNotFoundException;
import com.apisentinel.repository.ApiRepository;
import com.apisentinel.repository.ResponseHistoryRepository;
import com.apisentinel.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ResponseHistoryService {

    private final ResponseHistoryRepository responseHistoryRepository;
    private final ApiRepository apiRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public Page<ResponseHistoryDto> getHistory(Long apiId, Pageable pageable) {
        Long userId = getCurrentUser().getId();
        // Verify API belongs to user
        apiRepository.findByIdAndUserId(apiId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("API", apiId));
        return responseHistoryRepository.findByApiIdOrderByCheckedAtDesc(apiId, pageable)
                .map(this::toDto);
    }

    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmailWithRoles(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private ResponseHistoryDto toDto(ResponseHistory h) {
        return ResponseHistoryDto.builder()
                .id(h.getId())
                .apiId(h.getApi().getId())
                .statusCode(h.getStatusCode())
                .responseTime(h.getResponseTime())
                .isHealthy(h.isHealthy())
                .errorType(h.getErrorType())
                .errorMessage(h.getErrorMessage())
                .dnsLookupTime(h.getDnsLookupTime())
                .sslHandshakeTime(h.getSslHandshakeTime())
                .retryCount(h.getRetryCount())
                .checkedAt(h.getCheckedAt())
                .build();
    }
}
