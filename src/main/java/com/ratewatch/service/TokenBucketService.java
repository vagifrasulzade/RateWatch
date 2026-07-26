package com.ratewatch.service;

import com.ratewatch.domain.entity.RateLimitPolicy;
import com.ratewatch.dto.response.RateLimitDecision;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TokenBucketService {

    private final StringRedisTemplate redis;

    private final DefaultRedisScript<List> tokenBucketScript;


    public RateLimitDecision consume(String clientKey, RateLimitPolicy policy) {
        String redisKey = "rw:bucket:" + policy.getName() + ":" + clientKey;
        List<Long> result = redis.execute(tokenBucketScript, List.of(redisKey),
            String.valueOf(policy.getCapacity()),
            String.valueOf(policy.getRefillTokens()),
            String.valueOf(policy.getRefillPeriodMs()),
            String.valueOf(System.currentTimeMillis()),
            "1");

        boolean allowed = result.get(0) == 1L;
        long remaining = result.get(1);
        long retryMs = result.get(2);

        return RateLimitDecision.builder()
            .allowed(allowed)
            .remaining(remaining)
            .limit(policy.getCapacity())
            .retryAfter(Duration.ofMillis(retryMs))
            .policyName(policy.getName())
            .build();
    }
}
