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
    public String create(User user) {
        String rawToken = tokenGenerator.generateToken();
        String encodedToken = tokenGenerator.encodeToken(rawToken);
        Instant now = Instant.now();
        RefreshToken refreshToken =
                RefreshToken.create(
                        user, encodedToken, UUID.randomUUID(), now.plus(properties.validityDuration()));

        refreshTokenRepository.save(refreshToken);

        return rawToken;
    }

    @Transactional(noRollbackFor = RefreshTokenReuseException.class)
    public RefreshTokenRotationResponse rotate(String token) {
        String encodedToken = tokenGenerator.encodeToken(token);
        RefreshToken currentToken =
                refreshTokenRepository
                        .findByTokenForUpdate(encodedToken)
                        .orElseThrow(InvalidRefreshTokenException::new);
        Instant now = Instant.now();

        if (currentToken.isRevoked()) {
            refreshTokenRepository.revokeActiveByFamilyId(currentToken.getFamilyId(), now);

            throw new RefreshTokenReuseException();
        }

        if (currentToken.isExpired(now)) {
            throw new InvalidRefreshTokenException();
        }

        String rawToken = tokenGenerator.generateToken();
        String newEncodedToken = tokenGenerator.encodeToken(rawToken);
        RefreshToken replacement =
                RefreshToken.create(
                        currentToken.getUser(),
                        newEncodedToken,
                        currentToken.getFamilyId(),
                        now.plus(properties.validityDuration()));

        refreshTokenRepository.save(replacement);

        currentToken.replaceWith(replacement, now);

        return new RefreshTokenRotationResponse(currentToken.getUser().getId(), rawToken);
    }

    @Transactional
    public void revoke(String token) {
        String encodedToken = tokenGenerator.encodeToken(token);
        RefreshToken currentToken =
                refreshTokenRepository
                        .findByTokenForUpdate(encodedToken)
                        .orElseThrow(InvalidRefreshTokenException::new);

        refreshTokenRepository.revokeActiveByFamilyId(currentToken.getFamilyId(), Instant.now());
    }
}
