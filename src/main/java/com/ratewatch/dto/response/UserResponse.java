package com.ratewatch.dto.response;

import com.ratewatch.domain.enums.Role;

import java.time.Instant;

public record UserResponse(
    Long id,
    String username,
    String email,
    Role role,
    Boolean enabled,
    Instant createdAt
) {}
