package com.ratewatch.dto.response;

public record AuthResponse(
        String token,
        String tokenType,
        long expiresInSeconds,
        String username,
        String role
) {}
