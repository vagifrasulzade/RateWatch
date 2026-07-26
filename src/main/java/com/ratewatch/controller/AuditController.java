package com.ratewatch.controller;

import com.ratewatch.domain.entity.AuditLog;
import com.ratewatch.dto.response.AuditLogResponse;
import com.ratewatch.mapper.AuditLogMapper;
import com.ratewatch.repository.AuditLogRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/audit")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Audit")
public class AuditController {

    private final AuditLogRepository repository;
    private final AuditLogMapper mapper;

    @GetMapping
    public Page<AuditLogResponse> list(
            @RequestParam(required = false) String clientKey,
            @RequestParam(required = false) String eventType,
            @ParameterObject Pageable pageable) {

        Page<AuditLog> page;
        if (clientKey != null)      page = repository.findByClientKey(clientKey, pageable);
        else if (eventType != null) page = repository.findByEventType(eventType, pageable);
        else                        page = repository.findAll(pageable);
        return page.map(mapper::toResponse);
    }
}
