package com.bloodmoon.server.features.auth.event;

public record VerificationEmailRequestedEvent(
        String email,
        String token
) {
}
