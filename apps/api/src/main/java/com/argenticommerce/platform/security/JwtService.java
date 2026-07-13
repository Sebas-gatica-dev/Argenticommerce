package com.argenticommerce.platform.security;

import com.argenticommerce.platform.domain.UserScope;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class JwtService {

    private final SecretKey secretKey;
    private final long expirationMinutes;
    private final String issuer;

    public JwtService(
        @Value("${security.jwt.secret}") String secret,
        @Value("${security.jwt.expiration-minutes}") long expirationMinutes,
        @Value("${security.jwt.issuer}") String issuer
    ) {
        this.secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expirationMinutes = expirationMinutes;
        this.issuer = issuer;
    }

    public TokenPayload generateToken(AppPrincipal principal, Map<String, Object> extraClaims) {
        Instant now = Instant.now();
        Instant exp = now.plusSeconds(expirationMinutes * 60);

        var builder = Jwts.builder()
            .issuer(issuer)
            .subject(principal.email())
            .issuedAt(Date.from(now))
            .expiration(Date.from(exp))
            .claim("uid", principal.userId().toString())
            .claim("scope", principal.scope().name())
            .claim("roles", principal.roles())
            .claim("auth", principal.authorities());

        if (principal.tenantId() != null) {
            builder.claim("tenantId", principal.tenantId().toString());
        }
        if (principal.actingUserId() != null) {
            builder.claim("actingUserId", principal.actingUserId().toString());
        }
        if (principal.breakGlass()) {
            builder.claim("breakGlass", true);
        }
        extraClaims.forEach(builder::claim);

        String token = builder.signWith(secretKey).compact();
        return new TokenPayload(token, exp.getEpochSecond());
    }

    public AppPrincipal parse(String token) {
        Claims claims = Jwts.parser().verifyWith(secretKey).build().parseSignedClaims(token).getPayload();
        @SuppressWarnings("unchecked")
        List<String> authList = claims.get("auth", List.class);
        Set<String> authorities = new HashSet<>(authList == null ? List.of() : authList);
        @SuppressWarnings("unchecked")
        List<String> roleList = claims.get("roles", List.class);
        Set<String> roles = new HashSet<>(roleList == null ? List.of() : roleList);
        if (roles.isEmpty()) {
            roles = authorities.stream().filter(value -> value.startsWith("ROLE_")).collect(java.util.stream.Collectors.toSet());
        }

        String tenantRaw = claims.get("tenantId", String.class);
        String actingRaw = claims.get("actingUserId", String.class);

        return new AppPrincipal(
            UUID.fromString(claims.get("uid", String.class)),
            claims.getSubject(),
            claims.get("displayName", String.class) == null ? claims.getSubject() : claims.get("displayName", String.class),
            UserScope.valueOf(claims.get("scope", String.class)),
            tenantRaw == null ? null : UUID.fromString(tenantRaw),
            roles,
            authorities,
            actingRaw == null ? null : UUID.fromString(actingRaw),
            Boolean.TRUE.equals(claims.get("breakGlass", Boolean.class))
        );
    }

    public record TokenPayload(String token, long expiresAtEpochSeconds) {
    }
}
