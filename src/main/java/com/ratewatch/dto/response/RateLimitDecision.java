package com.ratewatch.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.time.Duration;

@Getter
@Builder
public class RateLimitDecision {
    private final boolean allowed;
    private final long remaining;
    private final long limit;
    private final Duration retryAfter;
    private final String policyName;
}
