package com.apisentinel.entity;

import com.apisentinel.enums.ErrorType;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "response_history")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResponseHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "api_id", nullable = false)
    private Api api;

    @Column(name = "status_code")
    private Integer statusCode;

    @Column(name = "response_time")
    private Long responseTime;

    @Column(name = "is_healthy", nullable = false)
    @Builder.Default
    private boolean isHealthy = false;

    @Enumerated(EnumType.STRING)
    @Column(name = "error_type", length = 100)
    @Builder.Default
    private ErrorType errorType = ErrorType.NONE;

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    @Column(name = "dns_lookup_time")
    private Long dnsLookupTime;

    @Column(name = "ssl_handshake_time")
    private Long sslHandshakeTime;

    @Column(name = "retry_count")
    @Builder.Default
    private Integer retryCount = 0;

    @Column(name = "checked_at", nullable = false)
    @Builder.Default
    private Instant checkedAt = Instant.now();
}
