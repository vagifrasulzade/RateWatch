package com.ratewatch.service;

import com.ratewatch.domain.entity.RateLimitPolicy;
import com.ratewatch.dto.response.RateLimitDecision;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
@RequiredArgsConstructor
public class FixedWindowService {

    private final StringRedisTemplate redis;

    public RateLimitDecision consume(String clientKey, RateLimitPolicy policy) {
        long windowMs = policy.getRefillPeriodMs();
        long windowIndex = System.currentTimeMillis() / windowMs;
        String key = "rw:fw:" + policy.getName() + ":" + clientKey + ":" + windowIndex;

        Long count = redis.opsForValue().increment(key);
        if (count != null && count == 1L) {
            redis.expire(key, Duration.ofMillis(windowMs));
        }
        long current = count == null ? 0 : count;
        long remaining = Math.max(0, policy.getCapacity() - current);
        boolean allowed = current <= policy.getCapacity();
        long retryMs = allowed ? 0 : windowMs - (System.currentTimeMillis() % windowMs);

        return RateLimitDecision.builder()
            .allowed(allowed)
            .remaining(remaining)
            .limit(policy.getCapacity())
            .retryAfter(Duration.ofMillis(retryMs))
            .policyName(policy.getName())
            .build();
    }
}
