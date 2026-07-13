package com.argenticommerce.platform.repository;

import com.argenticommerce.platform.domain.OrderEntity;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<OrderEntity, UUID> {
    Optional<OrderEntity> findByExternalReference(String externalReference);
    Optional<OrderEntity> findByIdAndTenantId(UUID id, UUID tenantId);
}