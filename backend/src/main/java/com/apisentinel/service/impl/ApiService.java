package com.apisentinel.service.impl;

import com.apisentinel.dto.request.ApiRequest;
import com.apisentinel.dto.response.ApiResponse;
import com.apisentinel.dto.response.ApiTagResponse;
import com.apisentinel.dto.response.EnvironmentResponse;
import com.apisentinel.entity.Api;
import com.apisentinel.entity.ApiTag;
import com.apisentinel.entity.Environment;
import com.apisentinel.entity.User;
import com.apisentinel.enums.ApiStatus;
import com.apisentinel.exception.ResourceNotFoundException;
import com.apisentinel.repository.ApiRepository;
import com.apisentinel.repository.ApiTagRepository;
import com.apisentinel.repository.EnvironmentRepository;
import com.apisentinel.repository.UserRepository;
import com.apisentinel.repository.specification.ApiSpecification;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.apisentinel.repository.specification.ApiSpecification;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ApiService {

    private final ApiRepository apiRepository;
    private final UserRepository userRepository;
    private final EnvironmentRepository environmentRepository;
    private final ApiTagRepository apiTagRepository;
    private final ObjectMapper objectMapper;

    @Transactional
    @CacheEvict(value = {"dashboard", "api-status"}, allEntries = true)
    public ApiResponse createApi(ApiRequest request) {
        User user = getCurrentUser();

        Api api = Api.builder()
                .user(user)
                .name(request.getName())
                .url(request.getUrl())
                .method(request.getMethod())
                .headers(serializeHeaders(request.getHeaders()))
                .requestBody(request.getRequestBody())
                .authType(request.getAuthType())
                .authValue(request.getAuthValue())
                .timeoutMs(request.getTimeoutMs())
                .checkIntervalMs(request.getCheckIntervalMs())
                .expectedStatusCode(request.getExpectedStatusCode())
                .description(request.getDescription())
                .lastStatus(ApiStatus.UNKNOWN)
                .isActive(true)
                .build();

        if (request.getEnvironmentId() != null) {
            Environment env = environmentRepository.findById(request.getEnvironmentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Environment", request.getEnvironmentId()));
            api.setEnvironment(env);
        }

        if (request.getTagIds() != null && !request.getTagIds().isEmpty()) {
            Set<ApiTag> tags = new HashSet<>(apiTagRepository.findAllById(request.getTagIds()));
            api.setTags(tags);
        }

        api = apiRepository.save(api);
        log.info("API created: {} (id={}) for user={}", api.getName(), api.getId(), user.getEmail());
        return toResponse(api);
    }

    @Transactional
    @CacheEvict(value = {"dashboard", "api-status"}, allEntries = true)
    public ApiResponse updateApi(Long id, ApiRequest request) {
        Api api = getApiForCurrentUser(id);

        api.setName(request.getName());
        api.setUrl(request.getUrl());
        api.setMethod(request.getMethod());
        api.setHeaders(serializeHeaders(request.getHeaders()));
        api.setRequestBody(request.getRequestBody());
        api.setAuthType(request.getAuthType());
        api.setAuthValue(request.getAuthValue());
        api.setTimeoutMs(request.getTimeoutMs());
        api.setCheckIntervalMs(request.getCheckIntervalMs());
        api.setExpectedStatusCode(request.getExpectedStatusCode());
        api.setDescription(request.getDescription());

        if (request.getEnvironmentId() != null) {
            Environment env = environmentRepository.findById(request.getEnvironmentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Environment", request.getEnvironmentId()));
            api.setEnvironment(env);
        } else {
            api.setEnvironment(null);
        }

        if (request.getTagIds() != null) {
            Set<ApiTag> tags = new HashSet<>(apiTagRepository.findAllById(request.getTagIds()));
            api.setTags(tags);
        }

        api = apiRepository.save(api);
        log.info("API updated: {} (id={})", api.getName(), api.getId());
        return toResponse(api);
    }

    @Transactional
    @CacheEvict(value = {"dashboard", "api-status"}, allEntries = true)
    public void deleteApi(Long id) {
        Api api = getApiForCurrentUser(id);
        apiRepository.delete(api);
        log.info("API deleted: {} (id={})", api.getName(), api.getId());
    }

    @Transactional
    @CacheEvict(value = {"dashboard", "api-status"}, allEntries = true)
    public ApiResponse pauseMonitoring(Long id) {
        Api api = getApiForCurrentUser(id);
        api.setMonitoringPaused(true);
        api.setLastStatus(ApiStatus.PAUSED);
        api = apiRepository.save(api);
        log.info("Monitoring paused for API id={}", id);
        return toResponse(api);
    }

    @Transactional
    @CacheEvict(value = {"dashboard", "api-status"}, allEntries = true)
    public ApiResponse resumeMonitoring(Long id) {
        Api api = getApiForCurrentUser(id);
        api.setMonitoringPaused(false);
        api.setLastStatus(ApiStatus.UNKNOWN);
        api = apiRepository.save(api);
        log.info("Monitoring resumed for API id={}", id);
        return toResponse(api);
    }

    @Transactional(readOnly = true)
    public ApiResponse getApi(Long id) {
        Api api = getApiForCurrentUser(id);
        return toResponse(api);
    }

    @Transactional(readOnly = true)
public Page<ApiResponse> getApis(
        String name,
        String status,
        String method,
        Pageable pageable) {

    Long userId = getCurrentUser().getId();

    return apiRepository.findAll(
            ApiSpecification.filter(name, status, method)
                    .and((root, query, cb) ->
                            cb.equal(root.get("user").get("id"), userId)
                    ),
            pageable
    ).map(this::toResponse);
}

    @Transactional(readOnly = true)
    public List<ApiResponse> getAllActiveApis() {
        Long userId = getCurrentUser().getId();
        return apiRepository.findByUserIdAndIsActiveTrue(userId)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    private Api getApiForCurrentUser(Long id) {
        User user = getCurrentUser();
        return apiRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("API", id));
    }

    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmailWithRoles(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + email));
    }

    public ApiResponse toResponse(Api api) {
        return ApiResponse.builder()
                .id(api.getId())
                .name(api.getName())
                .url(api.getUrl())
                .method(api.getMethod())
                .headers(deserializeHeaders(api.getHeaders()))
                .requestBody(api.getRequestBody())
                .authType(api.getAuthType())
                .timeoutMs(api.getTimeoutMs())
                .checkIntervalMs(api.getCheckIntervalMs())
                .isActive(api.isActive())
                .isMonitoringPaused(api.isMonitoringPaused())
                .expectedStatusCode(api.getExpectedStatusCode())
                .description(api.getDescription())
                .lastCheckedAt(api.getLastCheckedAt())
                .lastStatus(api.getLastStatus())
                .lastResponseTime(api.getLastResponseTime())
                .uptimePercentage(api.getUptimePercentage())
                .environment(api.getEnvironment() != null ? toEnvResponse(api.getEnvironment()) : null)
                .tags(api.getTags().stream().map(this::toTagResponse).collect(Collectors.toList()))
                .createdAt(api.getCreatedAt())
                .updatedAt(api.getUpdatedAt())
                .build();
    }

    private EnvironmentResponse toEnvResponse(Environment env) {
        return EnvironmentResponse.builder()
                .id(env.getId())
                .name(env.getName())
                .description(env.getDescription())
                .color(env.getColor())
                .createdAt(env.getCreatedAt())
                .build();
    }

    private ApiTagResponse toTagResponse(ApiTag tag) {
        return ApiTagResponse.builder()
                .id(tag.getId())
                .name(tag.getName())
                .color(tag.getColor())
                .build();
    }

    private String serializeHeaders(Map<String, String> headers) {
        if (headers == null || headers.isEmpty()) return null;
        try {
            return objectMapper.writeValueAsString(headers);
        } catch (Exception e) {
            return null;
        }
    }

    @SuppressWarnings("unchecked")
    private Map<String, String> deserializeHeaders(String headers) {
        if (headers == null || headers.isBlank()) return null;
        try {
            return objectMapper.readValue(headers, new TypeReference<Map<String, String>>() {});
        } catch (Exception e) {
            return null;
        }
    }
}
