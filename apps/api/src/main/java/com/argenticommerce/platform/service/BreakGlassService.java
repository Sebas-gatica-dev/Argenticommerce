package com.argenticommerce.platform.service;

import com.argenticommerce.platform.domain.BreakGlassToken;
import com.argenticommerce.platform.domain.UserAccount;
import com.argenticommerce.platform.dto.AuthResponse;
import com.argenticommerce.platform.dto.BreakGlassTokenResponse;
import com.argenticommerce.platform.dto.ConsumeBreakGlassTokenRequest;
import com.argenticommerce.platform.dto.CreateBreakGlassTokenRequest;
import com.argenticommerce.platform.dto.ImpersonationRequest;
import com.argenticommerce.platform.exception.NotFoundException;
import com.argenticommerce.platform.repository.BreakGlassTokenRepository;
import com.argenticommerce.platform.repository.UserAccountRepository;
import com.argenticommerce.platform.security.AppPrincipal;
import com.argenticommerce.platform.security.AppPrincipalFactory;
import com.argenticommerce.platform.tenant.TenantGuard;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.OffsetDateTime;
import java.util.HexFormat;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BreakGlassService {

    private final BreakGlassTokenRepository breakGlassTokenRepository;
    private final UserAccountRepository userAccountRepository;
    private final AppPrincipalFactory principalFactory;
    private final AuthService authService;
    private final TenantGuard tenantGuard;
    private final AuditService auditService;

    public BreakGlassService(
        BreakGlassTokenRepository breakGlassTokenRepository,
        UserAccountRepository userAccountRepository,
        AppPrincipalFactory principalFactory,
        AuthService authService,
        TenantGuard tenantGuard,
        AuditService auditService
    ) {
        this.breakGlassTokenRepository = breakGlassTokenRepository;
        this.userAccountRepository = userAccountRepository;
        this.principalFactory = principalFactory;
        this.authService = authService;
        this.tenantGuard = tenantGuard;
        this.auditService = auditService;
    }

    @Transactional
    public BreakGlassTokenResponse createToken(CreateBreakGlassTokenRequest request, String ipAddress) {
        userAccountRepository.findById(request.targetUserId()).orElseThrow(() -> new NotFoundException("Target user not found"));

        int ttl = request.ttlMinutes() > 0 ? request.ttlMinutes() : 15;
        String token = UUID.randomUUID() + "." + UUID.randomUUID();

        BreakGlassToken entry = new BreakGlassToken();
        entry.setTokenHash(sha256(token));
        entry.setTargetUserId(request.targetUserId());
        entry.setCreatedBy(tenantGuard.currentUserId());
        entry.setExpiresAt(OffsetDateTime.now().plusMinutes(ttl));
        breakGlassTokenRepository.save(entry);

        auditService.log("BREAK_GLASS_TOKEN_CREATED", "{\"targetUserId\":\"" + request.targetUserId() + "\"}", ipAddress, null);
        return new BreakGlassTokenResponse(token, entry.getExpiresAt());
    }

    @Transactional
    public AuthResponse consume(ConsumeBreakGlassTokenRequest request, String ipAddress) {
        String hash = sha256(request.token());
        BreakGlassToken token = breakGlassTokenRepository
            .findByTokenHashAndUsedAtIsNullAndExpiresAtAfter(hash, OffsetDateTime.now())
            .orElseThrow(() -> new NotFoundException("Token invalid or expired"));

        UserAccount target = userAccountRepository.findById(token.getTargetUserId())
            .orElseThrow(() -> new NotFoundException("Target user not found"));

        token.setUsedAt(OffsetDateTime.now());
        breakGlassTokenRepository.save(token);

        AppPrincipal principal = principalFactory.fromUser(target, token.getCreatedBy(), true);
        auditService.log("BREAK_GLASS_CONSUMED", "{\"targetUserId\":\"" + target.getId() + "\"}", ipAddress, target.getTenantId());
        return authService.tokenForPrincipal(principal, Map.of("displayName", target.getDisplayName()));
    }

    public AuthResponse impersonate(ImpersonationRequest request, String ipAddress) {
        AppPrincipal actor = tenantGuard.requirePrincipal();
        UserAccount target = userAccountRepository.findById(request.targetUserId())
            .orElseThrow(() -> new NotFoundException("Target user not found"));

        AppPrincipal principal = principalFactory.fromUser(target, actor.userId(), false);
        auditService.log("IMPERSONATION_STARTED", "{\"targetUserId\":\"" + target.getId() + "\",\"actorUserId\":\"" + actor.userId() + "\"}", ipAddress, target.getTenantId());
        return authService.tokenForPrincipal(principal, Map.of("displayName", target.getDisplayName()));
    }

    private String sha256(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(value.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (Exception ex) {
            throw new IllegalStateException("Cannot hash break glass token", ex);
        }
    }
}