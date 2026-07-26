package com.ratewatch.dto.request;

import com.ratewatch.domain.enums.PolicyAlgorithm;
import com.ratewatch.domain.enums.PolicyScope;
import jakarta.validation.constraints.*;

public record CreatePolicyRequest(
    @NotBlank @Size(max = 80)  String name,
    @NotBlank @Size(max = 255) String pathPattern,
    @Size(max = 10)            String httpMethod,
    @NotNull                   PolicyScope scope,
    @NotNull                   PolicyAlgorithm algorithm,
    @NotNull @Positive         Integer capacity,
    @NotNull @Positive         Integer refillTokens,
    @NotNull @Positive         Long refillPeriodMs,
    @NotNull @PositiveOrZero   Long blockDurationMs,
    @NotNull @Positive         Integer violationThreshold,
    @PositiveOrZero            Integer priority,
    Boolean enabled
) {}
