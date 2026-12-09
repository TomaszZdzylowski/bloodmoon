package com.bloodmoon.server.features.auth.dto.response;

public record TokenResponse(
        String accessToken,
        String refreshToken
) {
}
