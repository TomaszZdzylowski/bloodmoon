package com.bloodmoon.server.features.auth.dto.response;

import java.util.UUID;

public record RefreshTokenRotationResponse(
        UUID userId,
        String refreshToken
) {
}
