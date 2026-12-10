package com.bloodmoon.server.features.auth.config;

import jakarta.validation.constraints.NotNull;

import java.time.Duration;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@ConfigurationProperties(prefix = "app.security.refresh-token")
@Validated
public record RefreshTokenProperties(
        @NotNull Duration validityDuration
) {
}
