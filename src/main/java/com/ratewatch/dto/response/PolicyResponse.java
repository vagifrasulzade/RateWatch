package com.ratewatch.dto.response;

import com.ratewatch.domain.enums.PolicyAlgorithm;
import com.ratewatch.domain.enums.PolicyScope;

import java.time.Instant;

public record PolicyResponse(
    Long id,
    String name,
    String pathPattern,
    String httpMethod,
    PolicyScope scope,
    PolicyAlgorithm algorithm,
    Integer capacity,
    Integer refillTokens,
    Long refillPeriodMs,
    Long blockDurationMs,
    Integer violationThreshold,
    Integer priority,
    Boolean enabled,
    Instant createdAt,
    Instant updatedAt
) {}
