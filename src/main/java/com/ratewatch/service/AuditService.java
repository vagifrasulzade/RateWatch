package com.ratewatch.service;

import com.ratewatch.domain.entity.AuditLog;
import com.ratewatch.domain.enums.ClientType;
import com.ratewatch.repository.AuditLogRepository;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class AuditService {

    private final AuditLogRepository repository;
    private final MeterRegistry meterRegistry;

    @Async
    public void record(String eventType, String clientKey, ClientType type,
                       String path, String method, String policyName,
                       Map<String, Object> details) {

        Counter.builder("ratewatch.events")
            .tag("event", eventType)
            .tag("policy", policyName == null ? "unknown" : policyName)
            .register(meterRegistry)
            .increment();

        repository.save(AuditLog.builder()
            .eventType(eventType)
            .clientKey(clientKey)
            .clientType(type)
            .path(path)
            .httpMethod(method)
            .policyName(policyName)
            .details(details)
            .build());
    }
}
