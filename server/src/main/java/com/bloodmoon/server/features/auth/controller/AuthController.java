package com.bloodmoon.server.features.auth.controller;

import com.bloodmoon.server.features.auth.dto.request.LoginRequest;
import com.bloodmoon.server.features.auth.dto.request.LogoutRequest;
import com.bloodmoon.server.features.auth.dto.request.RefreshTokenRequest;
import com.bloodmoon.server.features.auth.dto.request.RegisterRequest;
import com.bloodmoon.server.features.auth.dto.response.LoginResponse;
import com.bloodmoon.server.features.auth.dto.response.TokenResponse;
import com.bloodmoon.server.features.auth.service.AuthService;
import com.bloodmoon.server.features.auth.service.EmailVerificationService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;
    private final EmailVerificationService emailVerificationService;

    @PostMapping("/register")
    public ResponseEntity<Void> register(@Valid @RequestBody RegisterRequest request) {
        authService.register(request);

        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@Valid @RequestBody LogoutRequest request) {
        authService.logout(request.refreshToken());

        return ResponseEntity.noContent().build();
    }

    @PostMapping("/refresh")
    public ResponseEntity<TokenResponse> refresh(@Valid @RequestBody RefreshTokenRequest request) {
        return ResponseEntity.ok(authService.refresh(request.refreshToken()));
    }

    @GetMapping("/verify-email")
    public ResponseEntity<Void> verifyEmail(@RequestParam @NotBlank String token) {
        emailVerificationService.verifyEmail(token);

        return ResponseEntity.noContent().build();
    }
}
