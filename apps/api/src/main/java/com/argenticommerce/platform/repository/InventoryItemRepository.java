package com.argenticommerce.platform.repository;

import com.argenticommerce.platform.domain.InventoryItem;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InventoryItemRepository extends JpaRepository<InventoryItem, UUID> {
    Optional<InventoryItem> findByTenantIdAndQrCode(UUID tenantId, String qrCode);
    List<InventoryItem> findByTenantId(UUID tenantId);
}