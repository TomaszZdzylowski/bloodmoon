package com.bloodmoon.server.features.auth.dto.response;

public record LoginResponse(
        String accessToken,
        String refreshToken
) {
}
