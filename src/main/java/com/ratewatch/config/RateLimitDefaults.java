package com.ratewatch.config;

import com.ratewatch.domain.enums.PolicyAlgorithm;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties(prefix = "ratewatch.defaults")
public record RateLimitDefaults(
        PolicyAlgorithm algorithm,
        int capacity,
        int refillTokens,
        Duration refillPeriod,
        Duration blockDuration,
        int violationThreshold
) {}
