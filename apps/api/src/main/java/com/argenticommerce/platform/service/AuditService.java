package com.argenticommerce.platform.service;

import com.argenticommerce.platform.domain.AuditLog;
import com.argenticommerce.platform.repository.AuditLogRepository;
import com.argenticommerce.platform.security.AppPrincipal;
import java.util.UUID;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class AuditService {

    private final AuditLogRepository auditLogRepository;

    public AuditService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    public void log(String action, String metadata, String ipAddress, UUID tenantId) {
        AuditLog log = new AuditLog();
        Object principal = SecurityContextHolder.getContext().getAuthentication() == null
            ? null
            : SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        if (principal instanceof AppPrincipal appPrincipal) {
            log.setActorUserId(appPrincipal.userId());
            log.setActorEmail(appPrincipal.email());
            if (tenantId == null) {
                tenantId = appPrincipal.tenantId();
            }
        }

        log.setTenantId(tenantId);
        log.setAction(action);
        log.setMetadata(metadata == null ? "{}" : metadata);
        log.setIpAddress(ipAddress);
        auditLogRepository.save(log);
    }
}