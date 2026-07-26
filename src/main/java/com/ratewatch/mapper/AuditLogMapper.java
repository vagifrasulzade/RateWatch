package com.ratewatch.mapper;

import com.ratewatch.domain.entity.AuditLog;
import com.ratewatch.dto.response.AuditLogResponse;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface AuditLogMapper {
    AuditLogResponse toResponse(AuditLog entity);
}
