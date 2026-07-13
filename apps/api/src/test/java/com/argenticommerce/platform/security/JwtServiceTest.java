package com.argenticommerce.platform.security;

import com.argenticommerce.platform.domain.UserScope;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class JwtServiceTest {

    @Test
    void shouldGenerateAndParseToken() {
        JwtService jwtService = new JwtService(
            "this-is-a-very-long-jwt-secret-for-tests-only-1234567890",
            60,
            "argenti-test"
        );

        UUID userId = UUID.randomUUID();
        UUID tenantId = UUID.randomUUID();

        AppPrincipal principal = new AppPrincipal(
            userId,
            "seller@test.local",
            "Seller",
            UserScope.TENANT,
            tenantId,
            Set.of("ROLE_TENANT_SELLER"),
            Set.of("ROLE_TENANT_SELLER", "TENANT:PRODUCT:READ"),
            null,
            false
        );

        JwtService.TokenPayload token = jwtService.generateToken(principal, Map.of("displayName", "Seller"));
        AppPrincipal parsed = jwtService.parse(token.token());

        Assertions.assertEquals(userId, parsed.userId());
        Assertions.assertEquals(tenantId, parsed.tenantId());
        Assertions.assertTrue(parsed.authorities().contains("TENANT:PRODUCT:READ"));
    }
}
