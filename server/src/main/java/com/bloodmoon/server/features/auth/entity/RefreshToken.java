package com.bloodmoon.server.features.auth.entity;

import com.bloodmoon.server.features.user.entity.User;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "refresh_tokens")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class RefreshToken {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "token", nullable = false, unique = true, length = 64)
    private String token;

    @Column(name = "family_id", nullable = false)
    private UUID familyId;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    @Column(name = "revoked_at")
    private Instant revokedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "replaced_by_id")
    private RefreshToken replacedBy;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    public static RefreshToken create(User user, String token, UUID familyId, Instant expiresAt) {
        RefreshToken refreshToken = new RefreshToken();

        refreshToken.user = user;
        refreshToken.token = token;
        refreshToken.familyId = familyId;
        refreshToken.expiresAt = expiresAt;
        refreshToken.createdAt = Instant.now();

        return refreshToken;
    }

    public void revoke(Instant revokedAt) {
        if (this.revokedAt == null) {
            this.revokedAt = revokedAt;
        }
    }

    public void replaceWith(RefreshToken replacement, Instant revokedAt) {
        revoke(revokedAt);

        this.replacedBy = replacement;
    }

    public boolean isExpired(Instant now) {
        return !expiresAt.isAfter(now);
    }

    public boolean isRevoked() {
        return revokedAt != null || replacedBy != null;
    }
}
