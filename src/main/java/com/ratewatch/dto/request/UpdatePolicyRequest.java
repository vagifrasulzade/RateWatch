package com.ratewatch.dto.request;

import com.ratewatch.domain.enums.PolicyAlgorithm;
import com.ratewatch.domain.enums.PolicyScope;

public record UpdatePolicyRequest(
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
    Boolean enabled
) {}
