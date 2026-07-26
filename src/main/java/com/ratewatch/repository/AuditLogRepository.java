package com.ratewatch.repository;

import com.ratewatch.domain.entity.AuditLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
    Page<AuditLog> findByClientKey(String clientKey, Pageable pageable);
    Page<AuditLog> findByEventType(String eventType, Pageable pageable);
}
