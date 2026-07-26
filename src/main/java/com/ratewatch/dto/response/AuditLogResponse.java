package com.ratewatch.dto.response;

import com.ratewatch.domain.enums.ClientType;

import java.time.Instant;
import java.util.Map;

public record AuditLogResponse(
    Long id,
    String eventType,
    String clientKey,
    ClientType clientType,
    String path,
    String httpMethod,
    String policyName,
    Map<String, Object> details,
    Instant occurredAt
) {}
