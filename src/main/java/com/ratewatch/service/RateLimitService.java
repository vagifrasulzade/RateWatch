package com.ratewatch.service;

import com.ratewatch.domain.entity.RateLimitPolicy;
import com.ratewatch.domain.enums.PolicyAlgorithm;
import com.ratewatch.dto.response.RateLimitDecision;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RateLimitService {

    private final TokenBucketService tokenBucket;
    private final FixedWindowService fixedWindow;

    public RateLimitDecision check(String clientKey, RateLimitPolicy policy) {
        return policy.getAlgorithm() == PolicyAlgorithm.TOKEN_BUCKET
            ? tokenBucket.consume(clientKey, policy)
            : fixedWindow.consume(clientKey, policy);
    }
}
