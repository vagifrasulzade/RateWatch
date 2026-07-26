package com.ratewatch.domain.entity;


import com.ratewatch.domain.enums.PolicyAlgorithm;
import com.ratewatch.domain.enums.PolicyScope;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "rate_limit_policy")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class RateLimitPolicy {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 80)
    private String name;

    @Column(name = "path_pattern", nullable = false)
    private String pathPattern;

    @Column(name = "http_method", length = 10)
    private String httpMethod;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PolicyScope scope;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PolicyAlgorithm algorithm;

    @Column(nullable = false)
    private Integer capacity;

    @Column(name = "refill_tokens", nullable = false)
    private Integer refillTokens;

    @Column(name = "refill_period_ms", nullable = false)
    private Long refillPeriodMs;

    @Column(name = "block_duration_ms", nullable = false)
    private Long blockDurationMs;

    @Column(name = "violation_threshold", nullable = false)
    private Integer violationThreshold;

    @Column(nullable = false)
    private Integer priority;

    @Column(nullable = false)
    private Boolean enabled;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @PrePersist
    void onCreate() {
        Instant now = Instant.now();
        createdAt = now;
        updatedAt = now;
        if (enabled == null) enabled = true;
        if (priority == null) priority = 100;
    }

    @PreUpdate
    void onUpdate() { updatedAt = Instant.now(); }
}
