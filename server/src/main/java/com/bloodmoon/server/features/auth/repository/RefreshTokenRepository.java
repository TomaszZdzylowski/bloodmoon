package com.bloodmoon.server.features.auth.repository;

import com.bloodmoon.server.features.auth.entity.RefreshToken;
import jakarta.persistence.LockModeType;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, UUID> {
    Optional<RefreshToken> findByToken(String token);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query(
            """
                    SELECT rt
                    FROM RefreshToken rt
                    WHERE rt.token = :token
                    """)
    Optional<RefreshToken> findByTokenForUpdate(@Param("token") String token);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query(
            """
                    UPDATE RefreshToken rt
                    SET rt.revokedAt = :revokedAt
                    WHERE rt.familyId = :familyId
                      AND rt.revokedAt IS NULL
                    """)
    int revokeActiveByFamilyId(@Param("familyId") UUID familyId, @Param("revokedAt") Instant revokedAt);
}
