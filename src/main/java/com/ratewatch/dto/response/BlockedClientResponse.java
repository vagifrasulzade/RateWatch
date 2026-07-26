package com.ratewatch.dto.response;

import com.ratewatch.domain.enums.BlockReason;
import com.ratewatch.domain.enums.ClientType;

import java.time.Instant;

public record BlockedClientResponse(
    Long id,
    String clientKey,
    ClientType clientType,
    BlockReason reason,
    String policyName,
    Instant blockedAt,
    Instant expiresAt,
    Boolean active,
    String unblockedBy,
    Instant unblockedAt
) {}
