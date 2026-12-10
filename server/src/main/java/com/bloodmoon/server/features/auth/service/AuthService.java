package com.bloodmoon.server.features.auth.service;

import com.bloodmoon.server.features.auth.dto.request.LoginRequest;
import com.bloodmoon.server.features.auth.dto.request.RegisterRequest;
import com.bloodmoon.server.features.auth.dto.response.LoginResponse;
import com.bloodmoon.server.features.auth.dto.response.RefreshTokenRotationResponse;
import com.bloodmoon.server.features.auth.dto.response.TokenResponse;
import com.bloodmoon.server.features.auth.event.VerificationEmailRequestedEvent;
import com.bloodmoon.server.features.auth.exception.AccountUnavailableException;
import com.bloodmoon.server.features.auth.exception.EmailAlreadyRegisteredException;
import com.bloodmoon.server.features.auth.exception.InvalidCredentialsException;
import com.bloodmoon.server.features.user.entity.User;
import com.bloodmoon.server.features.user.mapper.UserMapper;
import com.bloodmoon.server.features.user.repository.UserRepository;
import jakarta.transaction.Transactional;

import java.util.Locale;

import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final EmailVerificationService emailVerificationService;
    private final ApplicationEventPublisher eventPublisher;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;

    @Transactional
    public void register(RegisterRequest request) {
        String email = normalizeEmail(request.email());

        if (!isEmailAvailable(email)) {
            throw new EmailAlreadyRegisteredException();
        }

        User savedUser = userRepository.save(createUser(request, email, passwordEncoder.encode(request.password())));
        String verificationToken = emailVerificationService.createVerificationToken(savedUser);

        eventPublisher.publishEvent(new VerificationEmailRequestedEvent(savedUser.getEmail(), verificationToken));
    }

    @Transactional
    public LoginResponse login(LoginRequest request) {
        String email = normalizeEmail(request.email());
        User user = userRepository.findByEmailIgnoreCase(email).orElseThrow(InvalidCredentialsException::new);

        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new InvalidCredentialsException();
        }

        if (!user.canAuthenticate()) {
            throw new AccountUnavailableException();
        }

        String accessToken = jwtService.generateAccessToken(user.getId());
        String refreshToken = refreshTokenService.create(user);

        return new LoginResponse(accessToken, refreshToken);
    }

    @Transactional
    public void logout(String rawRefreshToken) {
        refreshTokenService.revoke(rawRefreshToken);;

    }

    public TokenResponse refresh(String rawRefreshToken) {
        RefreshTokenRotationResponse rotation = refreshTokenService.rotate(rawRefreshToken);
        String accessToken = jwtService.generateAccessToken(rotation.userId());

        return new TokenResponse(accessToken, rotation.refreshToken());
    }

    private User createUser(RegisterRequest request, String email, String password) {
        return userMapper.toEntity(request, email, password);
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private boolean isEmailAvailable(String email) {
        return !userRepository.existsByEmailIgnoreCase(email);
    }
}
