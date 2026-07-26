package com.ratewatch.service;

import com.ratewatch.config.RateLimitDefaults;
import com.ratewatch.domain.entity.RateLimitPolicy;
import com.ratewatch.domain.enums.PolicyScope;
import com.ratewatch.repository.RateLimitPolicyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.util.AntPathMatcher;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PolicyResolverService {

    private final RateLimitPolicyRepository repository;
    private final RateLimitDefaults defaults;
    private final AntPathMatcher matcher = new AntPathMatcher();

    @Cacheable("policies")
    public List<RateLimitPolicy> loadEnabled() {
        return repository.findByEnabledTrueOrderByPriorityAsc();
    }

    public Optional<RateLimitPolicy> resolve(String path, String method) {
        return loadEnabled().stream()
            .filter(p -> matcher.match(p.getPathPattern(), path))
            .filter(p -> p.getHttpMethod() == null || p.getHttpMethod().equalsIgnoreCase(method))
            .findFirst();
    }

    public RateLimitPolicy fallback() {
        return RateLimitPolicy.builder()
            .name("__default__")
            .pathPattern("/**")
            .scope(PolicyScope.IP_OR_USER)
            .algorithm(defaults.algorithm())
            .capacity(defaults.capacity())
            .refillTokens(defaults.refillTokens())
            .refillPeriodMs(defaults.refillPeriod().toMillis())
            .blockDurationMs(defaults.blockDuration().toMillis())
            .violationThreshold(defaults.violationThreshold())
            .priority(Integer.MAX_VALUE)
            .enabled(true)
            .build();
    }
}
