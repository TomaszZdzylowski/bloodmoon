package com.bloodmoon.server.features.auth.repository;

import com.bloodmoon.server.features.auth.entity.EmailVerificationToken;
import jakarta.persistence.LockModeType;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface EmailVerificationTokenRepository extends JpaRepository<EmailVerificationToken, UUID> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query(
            """
                    SELECT t
                    FROM EmailVerificationToken t
                    JOIN FETCH t.user
                     WHERE t.token = :token
                    """)
    Optional<EmailVerificationToken> findByTokenForUpdate(@Param("token") String token);

    void deleteAllByUserIdAndUsedAtIsNull(UUID userId);
}
