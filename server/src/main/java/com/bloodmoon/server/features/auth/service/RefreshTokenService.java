package com.bloodmoon.server.features.auth.service;

import com.bloodmoon.server.core.security.utiil.TokenGenerator;
import com.bloodmoon.server.features.auth.config.RefreshTokenProperties;
import com.bloodmoon.server.features.auth.dto.response.RefreshTokenRotationResponse;
import com.bloodmoon.server.features.auth.entity.RefreshToken;
import com.bloodmoon.server.features.auth.exception.InvalidRefreshTokenException;
import com.bloodmoon.server.features.auth.exception.RefreshTokenReuseException;
import com.bloodmoon.server.features.auth.repository.RefreshTokenRepository;
import com.bloodmoon.server.features.user.entity.User;

import java.time.Instant;
import java.util.UUID;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {
    private final RefreshTokenRepository refreshTokenRepository;
    private final RefreshTokenProperties properties;
    private final TokenGenerator tokenGenerator;

    @Transactional
    public String createRefreshToken(User user) {
        String rawToken = tokenGenerator.generateToken();
        String tokenHash = tokenGenerator.encodeToken(rawToken);
        Instant now = Instant.now();
        RefreshToken refreshToken =
                RefreshToken.create(
                        user, tokenHash, UUID.randomUUID(), now.plus(properties.validityDuration()));

        refreshTokenRepository.save(refreshToken);

        return rawToken;
    }

    @Transactional(noRollbackFor = RefreshTokenReuseException.class)
    public RefreshTokenRotationResponse rotateRefreshToken(String rawToken) {
        String tokenHash = tokenGenerator.encodeToken(rawToken);
        RefreshToken currentToken =
                refreshTokenRepository
                        .findByTokenForUpdate(tokenHash)
                        .orElseThrow(InvalidRefreshTokenException::new);
        Instant now = Instant.now();

        if (currentToken.isRevoked()) {
            refreshTokenRepository.revokeActiveByFamilyId(currentToken.getFamilyId(), now);

            throw new RefreshTokenReuseException();
        }

        if (currentToken.isExpired(now)) {
            throw new InvalidRefreshTokenException();
        }

        String newRawToken = tokenGenerator.generateToken();
        String newTokenHash = tokenGenerator.encodeToken(newRawToken);
        RefreshToken replacement =
                RefreshToken.create(
                        currentToken.getUser(),
                        newTokenHash,
                        currentToken.getFamilyId(),
                        now.plus(properties.validityDuration()));

        refreshTokenRepository.save(replacement);

        currentToken.replaceWith(replacement, now);

        return new RefreshTokenRotationResponse(currentToken.getUser().getId(), newRawToken);
    }
}
