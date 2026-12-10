package com.bloodmoon.server.features.auth.service;

import com.bloodmoon.server.core.security.utiil.TokenGenerator;
import com.bloodmoon.server.features.auth.config.EmailVerificationProperties;
import com.bloodmoon.server.features.auth.entity.EmailVerificationToken;
import com.bloodmoon.server.features.auth.exception.InvalidEmailVerificationTokenException;
import com.bloodmoon.server.features.auth.repository.EmailVerificationTokenRepository;
import com.bloodmoon.server.features.user.entity.User;
import jakarta.transaction.Transactional;

import java.time.Instant;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailVerificationService {
    private final EmailVerificationTokenRepository tokenRepository;
    private final TokenGenerator tokenGenerator;
    private final EmailVerificationProperties properties;

    @Transactional
    public String createVerificationToken(User user) {
        if (user.isEmailVerified()) {
            throw new IllegalStateException("User email is already verified");
        }

        tokenRepository.deleteAllByUserIdAndUsedAtIsNull(user.getId());

        String rawToken = tokenGenerator.generateToken();
        String encodedToken = tokenGenerator.encodeToken(rawToken);
        Instant expiresAt = Instant.now().plus(properties.tokenValidityDuration());
        EmailVerificationToken verificationToken = new EmailVerificationToken(user, encodedToken, expiresAt);

        tokenRepository.save(verificationToken);

        return rawToken;
    }

    @Transactional
    public void verifyEmail(String rawToken) {
        String encodedToken = tokenGenerator.encodeToken(rawToken);
        EmailVerificationToken verificationToken =
                tokenRepository
                        .findByTokenForUpdate(encodedToken)
                        .orElseThrow(InvalidEmailVerificationTokenException::new);

        if (!verificationToken.isValid()) {
            throw new InvalidEmailVerificationTokenException();
        }

        User user = verificationToken.getUser();

        if (user.isEmailVerified()) {
            throw new InvalidEmailVerificationTokenException();
        }

        verificationToken.markAsUsed();

        user.verifyEmail();
        user.activate();
    }
}
