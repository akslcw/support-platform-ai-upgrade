package com.example.support.ai.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties(prefix = "ai.service")
public record AiServiceProperties(
        String baseUrl,
        Duration connectTimeout,
        Duration requestTimeout
) {
    public AiServiceProperties {
        if (baseUrl == null || baseUrl.isBlank()) baseUrl = "http://localhost:8000";
        if (connectTimeout == null) connectTimeout = Duration.ofSeconds(2);
        if (requestTimeout == null) requestTimeout = Duration.ofSeconds(8);
    }
}
