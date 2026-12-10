package com.bloodmoon.server.features.auth.config;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.Duration;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.security.email-verification")
public record EmailVerificationProperties(
        @NotNull @Positive Duration tokenValidityDuration
) {
}
