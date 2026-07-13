package com.argenticommerce.platform.service;

import com.argenticommerce.platform.domain.UserAccount;
import com.argenticommerce.platform.dto.AuthResponse;
import com.argenticommerce.platform.dto.LoginRequest;
import com.argenticommerce.platform.dto.UserProfile;
import com.argenticommerce.platform.exception.UnauthorizedException;
import com.argenticommerce.platform.repository.UserAccountRepository;
import com.argenticommerce.platform.security.AppPrincipal;
import com.argenticommerce.platform.security.AppPrincipalFactory;
import com.argenticommerce.platform.security.JwtService;
import com.argenticommerce.platform.tenant.TenantGuard;
import java.util.Map;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserAccountRepository userAccountRepository;
    private final PasswordEncoder passwordEncoder;
    private final AppPrincipalFactory principalFactory;
    private final JwtService jwtService;
    private final TenantGuard tenantGuard;

    public AuthService(
        UserAccountRepository userAccountRepository,
        PasswordEncoder passwordEncoder,
        AppPrincipalFactory principalFactory,
        JwtService jwtService,
        TenantGuard tenantGuard
    ) {
        this.userAccountRepository = userAccountRepository;
        this.passwordEncoder = passwordEncoder;
        this.principalFactory = principalFactory;
        this.jwtService = jwtService;
        this.tenantGuard = tenantGuard;
    }

    public AuthResponse login(LoginRequest request) {
        UserAccount user = userAccountRepository.findByEmailIgnoreCase(request.email())
            .orElseThrow(() -> new UnauthorizedException("Invalid credentials"));

        if (!user.isEnabled() || !passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new UnauthorizedException("Invalid credentials");
        }

        AppPrincipal principal = principalFactory.fromUser(user, null, false);
        return tokenForPrincipal(principal, Map.of("displayName", user.getDisplayName()));
    }

    public AuthResponse tokenForPrincipal(AppPrincipal principal, Map<String, Object> extraClaims) {
        JwtService.TokenPayload token = jwtService.generateToken(principal, extraClaims);
        return new AuthResponse(token.token(), token.expiresAtEpochSeconds(), toProfile(principal));
    }

    public UserProfile me() {
        return toProfile(tenantGuard.requirePrincipal());
    }

    public UserProfile toProfile(AppPrincipal principal) {
        return new UserProfile(
            principal.userId(),
            principal.email(),
            principal.displayName(),
            principal.scope().name(),
            principal.tenantId(),
            principal.roles(),
            principal.authorities()
        );
    }
}
