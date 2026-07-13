package com.argenticommerce.platform.repository;

import com.argenticommerce.platform.domain.BreakGlassToken;
import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BreakGlassTokenRepository extends JpaRepository<BreakGlassToken, UUID> {
    Optional<BreakGlassToken> findByTokenHashAndUsedAtIsNullAndExpiresAtAfter(String tokenHash, OffsetDateTime now);
}