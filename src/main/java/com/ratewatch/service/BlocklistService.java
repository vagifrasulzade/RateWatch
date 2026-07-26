package com.ratewatch.service;

import com.ratewatch.domain.entity.BlockedClient;
import com.ratewatch.domain.entity.RateLimitPolicy;
import com.ratewatch.domain.enums.BlockReason;
import com.ratewatch.domain.enums.ClientType;
import com.ratewatch.repository.BlockedClientRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class BlocklistService {

    private static final String BLOCK_KEY = "rw:block:";
    private static final String VIOL_KEY  = "rw:viol:";

    private final StringRedisTemplate redis;
    private final BlockedClientRepository repository;

    public boolean isBlocked(String clientKey) {
        return Boolean.TRUE.equals(redis.hasKey(BLOCK_KEY + clientKey));
    }

    public Duration timeUntilUnblock(String clientKey) {
        Long ttl = redis.getExpire(BLOCK_KEY + clientKey);
        return ttl == null || ttl < 0 ? Duration.ZERO : Duration.ofSeconds(ttl);
    }

    @Transactional
    public boolean registerViolation(String clientKey, ClientType type, RateLimitPolicy policy) {
        String vKey = VIOL_KEY + policy.getName() + ":" + clientKey;
        Long count = redis.opsForValue().increment(vKey);
        if (count != null && count == 1L) {
            redis.expire(vKey, Duration.ofMillis(policy.getRefillPeriodMs() * 3));
        }
        if (count != null && count >= policy.getViolationThreshold()) {
            block(clientKey, type, BlockReason.RATE_LIMIT_VIOLATION,
                    policy.getName(), Duration.ofMillis(policy.getBlockDurationMs()));
            redis.delete(vKey);
            return true;
        }
        return false;
    }

    @Transactional
    public BlockedClient block(String clientKey, ClientType type, BlockReason reason,
                               String policyName, Duration duration) {
        redis.opsForValue().set(BLOCK_KEY + clientKey, reason.name(), duration);

        Instant expiresAt = Instant.now().plus(duration);
        BlockedClient existing = repository
            .findByClientKeyAndClientTypeAndActiveTrue(clientKey, type)
            .orElse(null);
        if (existing != null) {
            existing.setExpiresAt(expiresAt);
            existing.setReason(reason);
            existing.setPolicyName(policyName);
            return existing;
        }
        BlockedClient bc = BlockedClient.builder()
            .clientKey(clientKey).clientType(type).reason(reason)
            .policyName(policyName).expiresAt(expiresAt).active(true)
            .build();
        return repository.save(bc);
    }

    @Transactional
    public boolean unblock(String clientKey, ClientType type, String actor) {
        redis.delete(BLOCK_KEY + clientKey);
        Optional<BlockedClient> opt =
            repository.findByClientKeyAndClientTypeAndActiveTrue(clientKey, type);
        opt.ifPresent(bc -> {
            bc.setActive(false);
            bc.setUnblockedAt(Instant.now());
            bc.setUnblockedBy(actor);
        });
        return opt.isPresent();
    }

    @Scheduled(fixedDelay = 300_000L)
    @Transactional
    public void cleanupExpired() {
        int deactivated = repository.deactivateExpired(Instant.now());
        if (deactivated > 0) log.info("Deactivated {} expired blocks", deactivated);
    }
}
