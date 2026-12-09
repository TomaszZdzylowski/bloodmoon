package com.bloodmoon.server.features.auth.service;

import com.bloodmoon.server.features.auth.config.AccessTokenProperties;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class JwtService {
    private final JwtEncoder jwtEncoder;
    private final AccessTokenProperties properties;

    public String generateAccessToken(UUID id) {
        Instant now = Instant.now();

        JwtClaimsSet claims =
                JwtClaimsSet.builder()
                        .issuer(properties.issuer())
                        .subject(id.toString())
                        .audience(List.of(properties.audience()))
                        .issuedAt(now)
                        .expiresAt(now.plus(properties.validityDuration()))
                        .id(UUID.randomUUID().toString())
                        .claim("token_use", "access")
                        .build();

        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).type("JWT").build();

        Jwt jwt = jwtEncoder.encode(JwtEncoderParameters.from(header, claims));

        return jwt.getTokenValue();
    }
}
