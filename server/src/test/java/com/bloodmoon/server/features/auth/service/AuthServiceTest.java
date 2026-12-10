package com.bloodmoon.server.features.auth.service;

import com.bloodmoon.server.features.auth.dto.request.LoginRequest;
import com.bloodmoon.server.features.auth.dto.request.LogoutRequest;
import com.bloodmoon.server.features.auth.dto.request.RegisterRequest;
import com.bloodmoon.server.features.auth.dto.response.LoginResponse;
import com.bloodmoon.server.features.auth.dto.response.RefreshTokenRotationResponse;
import com.bloodmoon.server.features.auth.event.VerificationEmailRequestedEvent;
import com.bloodmoon.server.features.auth.exception.EmailAlreadyRegisteredException;
import com.bloodmoon.server.features.auth.exception.InvalidCredentialsException;
import com.bloodmoon.server.features.user.entity.User;
import com.bloodmoon.server.features.user.mapper.UserMapper;
import com.bloodmoon.server.features.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.UUID;

import static org.hibernate.validator.internal.util.Contracts.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserMapper userMapper;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private EmailVerificationService emailVerificationService;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    @Mock
    private JwtService jwtService;

    @Mock
    private RefreshTokenService refreshTokenService;

    @InjectMocks
    private AuthService authService;

    private User user;

    @BeforeEach
    void setUp() {
        user = mock(User.class);
    }

    @Test
    void shouldRegisterUserSuccessfully() {
        RegisterRequest request = new RegisterRequest(
                "test@example.com",
                "password123",
                "John",
                "Doe"
        );

        String hashedPassword = "hashed-password";
        String verificationToken = "verification-token";

        when(userRepository.existsByEmailIgnoreCase("test@example.com")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn(hashedPassword);
        when(userMapper.toEntity(request, "test@example.com", hashedPassword)).thenReturn(user);
        when(userRepository.save(user)).thenReturn(user);
        when(emailVerificationService.createVerificationToken(user)).thenReturn(verificationToken);
        when(user.getEmail()).thenReturn("test@example.com");

        authService.register(request);

        verify(userRepository).existsByEmailIgnoreCase("test@example.com");
        verify(passwordEncoder).encode("password123");
        verify(userRepository).save(user);

        verify(emailVerificationService).createVerificationToken(user);
        verify(eventPublisher).publishEvent(any(VerificationEmailRequestedEvent.class));
    }

    @Test
    void shouldNormalizeEmailDuringRegistration() {
        RegisterRequest request = new RegisterRequest(
                "  TEST@EXAMPLE.COM  ",
                "password123",
                "John",
                "Doe"
        );

        when(userRepository.existsByEmailIgnoreCase("test@example.com")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("hashed");
        when(userMapper.toEntity(request, "test@example.com", "hashed")).thenReturn(user);
        when(userRepository.save(user)).thenReturn(user);
        when(emailVerificationService.createVerificationToken(user)).thenReturn("verification-token");
        when(user.getEmail()).thenReturn("test@example.com");

        authService.register(request);

        verify(userRepository).existsByEmailIgnoreCase("test@example.com");
        verify(userMapper).toEntity(request, "test@example.com", "hashed");
    }

    @Test
    void shouldThrowExceptionWhenEmailAlreadyRegistered() {
        RegisterRequest request = new RegisterRequest(
                "test@example.com",
                "password123",
                "John",
                "Doe"
        );

        when(userRepository.existsByEmailIgnoreCase("test@example.com")).thenReturn(true);

        assertThrows(EmailAlreadyRegisteredException.class, () -> authService.register(request));

        verify(userRepository, never()).save(any());
        verify(passwordEncoder, never()).encode(anyString());
        verify(emailVerificationService, never()).createVerificationToken(any());
        verify(eventPublisher, never()).publishEvent(any());
    }

    @Test
    void shouldLoginSuccessfully() {
        LoginRequest request = new LoginRequest("test@example.com", "password123");
        UUID id = UUID.randomUUID();

        when(userRepository.findByEmailIgnoreCase("test@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("password123", "hashed-password")).thenReturn(true);
        when(user.getPassword()).thenReturn("hashed-password");
        when(user.canAuthenticate()).thenReturn(true);
        when(user.getId()).thenReturn(id);
        when(jwtService.generateAccessToken(id)).thenReturn("access-token");
        when(refreshTokenService.create(user)).thenReturn("refresh-token");

        LoginResponse response = authService.login(request);

        assertNotNull(response);
        assertEquals("access-token", response.accessToken());
        assertEquals("refresh-token", response.refreshToken());

        verify(jwtService).generateAccessToken(id);
        verify(refreshTokenService).create(user);
    }

    @Test
    void shouldThrowExceptionWhenPasswordIsInvalid() {
        LoginRequest request = new LoginRequest("test@example.com", "wrong-password");

        when(userRepository.findByEmailIgnoreCase("test@example.com")).thenReturn(Optional.of(user));
        when(user.getPassword()).thenReturn("hashed-password");
        when(passwordEncoder.matches("wrong-password", "hashed-password")).thenReturn(false);

        assertThrows(InvalidCredentialsException.class, () -> authService.login(request));

        verify(jwtService, never()).generateAccessToken(any());
        verify(refreshTokenService, never()).create(any());
    }

    @Test
    void shouldThrowExceptionWhenUserDoesNotExist() {
        LoginRequest request = new LoginRequest("unknown@example.com", "password123");

        when(userRepository.findByEmailIgnoreCase("unknown@example.com")).thenReturn(Optional.empty());

        assertThrows(InvalidCredentialsException.class, () -> authService.login(request));

        verify(passwordEncoder, never()).matches(anyString(), anyString());
    }

    @Test
    void shouldRefreshTokensSuccessfully() {
        String rawRefreshToken = "old-refresh-token";
        UUID id = UUID.randomUUID();

        RefreshTokenRotationResponse rotation = new RefreshTokenRotationResponse(id, "new-refresh-token");

        when(refreshTokenService.rotate(rawRefreshToken)).thenReturn(rotation);
        when(jwtService.generateAccessToken(id)).thenReturn("new-access-token");

        var response = authService.refresh(rawRefreshToken);

        assertEquals("new-access-token", response.accessToken());
        assertEquals("new-refresh-token", response.refreshToken());

        verify(refreshTokenService).rotate(rawRefreshToken);
        verify(jwtService).generateAccessToken(id);
    }
}