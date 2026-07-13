package com.argenticommerce.platform.repository;

import com.argenticommerce.platform.domain.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
}