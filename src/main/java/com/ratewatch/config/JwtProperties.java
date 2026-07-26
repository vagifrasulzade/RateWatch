package com.ratewatch.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties(prefix = "ratewatch.jwt")
public record JwtProperties(String secret, Duration expiration) {}
