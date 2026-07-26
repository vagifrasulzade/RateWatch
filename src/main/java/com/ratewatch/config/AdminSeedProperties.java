package com.ratewatch.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "ratewatch.admin")
public record AdminSeedProperties(String username, String email, String password) {}
