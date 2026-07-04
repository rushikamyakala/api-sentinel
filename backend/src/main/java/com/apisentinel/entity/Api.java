package com.apisentinel.entity;

import com.apisentinel.enums.ApiStatus;
import com.apisentinel.enums.AuthType;
import com.apisentinel.enums.HttpMethodType;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "apis")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Api extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "environment_id")
    private Environment environment;

    @Column(name = "name", nullable = false, length = 255)
    private String name;

    @Column(name = "url", nullable = false, columnDefinition = "TEXT")
    private String url;

    @Enumerated(EnumType.STRING)
    @Column(name = "method", nullable = false, length = 10)
    @Builder.Default
    private HttpMethodType method = HttpMethodType.GET;

@Column(name = "headers", columnDefinition = "jsonb")
private String headers;

    @Column(name = "request_body")
private String requestBody;

    @Enumerated(EnumType.STRING)
    @Column(name = "auth_type", length = 50)
    @Builder.Default
    private AuthType authType = AuthType.NONE;

    @Column(name = "auth_value", columnDefinition = "TEXT")
    private String authValue;

    @Column(name = "timeout_ms", nullable = false)
    @Builder.Default
    private Integer timeoutMs = 10000;

    @Column(name = "check_interval_ms", nullable = false)
    @Builder.Default
    private Integer checkIntervalMs = 60000;

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private boolean isActive = true;

    @Column(name = "is_monitoring_paused", nullable = false)
    @Builder.Default
    private boolean isMonitoringPaused = false;

    @Column(name = "expected_status_code")
    @Builder.Default
    private Integer expectedStatusCode = 200;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "last_checked_at")
    private Instant lastCheckedAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "last_status", length = 20)
    @Builder.Default
    private ApiStatus lastStatus = ApiStatus.UNKNOWN;

    @Column(name = "last_response_time")
    private Long lastResponseTime;

    @Column(name = "uptime_percentage", precision = 5, scale = 2)
    @Builder.Default
    private BigDecimal uptimePercentage = BigDecimal.valueOf(100.00);

    @Version
    @Column(name = "version", nullable = false)
    @Builder.Default
    private Long version = 0L;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "api_tag_mapping",
            joinColumns = @JoinColumn(name = "api_id"),
            inverseJoinColumns = @JoinColumn(name = "tag_id")
    )
    @Builder.Default
    private Set<ApiTag> tags = new HashSet<>();

    public boolean shouldCheck() {
        return isActive && !isMonitoringPaused;
    }
}
