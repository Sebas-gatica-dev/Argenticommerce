package com.argenticommerce.platform.service;

import com.argenticommerce.platform.domain.InventoryItem;
import com.argenticommerce.platform.domain.InventoryItemStatus;
import com.argenticommerce.platform.dto.InventoryItemResponse;
import com.argenticommerce.platform.dto.UpdateInventoryStatusRequest;
import com.argenticommerce.platform.exception.BadRequestException;
import com.argenticommerce.platform.exception.NotFoundException;
import com.argenticommerce.platform.repository.InventoryItemRepository;
import com.argenticommerce.platform.tenant.TenantGuard;
import java.util.List;
import java.util.UUID;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InventoryQrService {

    public static final String FLAG_KEY = "inventory.qr";

    private final InventoryItemRepository inventoryItemRepository;
    private final FeatureFlagService featureFlagService;
    private final TenantGuard tenantGuard;
    private final SubscriptionService subscriptionService;

    public InventoryQrService(
        InventoryItemRepository inventoryItemRepository,
        FeatureFlagService featureFlagService,
        TenantGuard tenantGuard,
        SubscriptionService subscriptionService
    ) {
        this.inventoryItemRepository = inventoryItemRepository;
        this.featureFlagService = featureFlagService;
        this.tenantGuard = tenantGuard;
        this.subscriptionService = subscriptionService;
    }

    @PreAuthorize("hasAuthority('TENANT:INVENTORY:QR')")
    public List<InventoryItemResponse> list() {
        UUID tenantId = tenantGuard.requireTenantId();
        ensureEnabled(tenantId);
        return inventoryItemRepository.findByTenantId(tenantId).stream().map(this::toResponse).toList();
    }

    @PreAuthorize("hasAuthority('TENANT:INVENTORY:QR')")
    @Transactional
    public InventoryItemResponse create(String sku) {
        UUID tenantId = tenantGuard.requireTenantId();
        ensureEnabled(tenantId);

        InventoryItem item = new InventoryItem();
        item.setTenantId(tenantId);
        item.setSku(sku);
        item.setStatus(InventoryItemStatus.AVAILABLE);
        item.setQrCode("INV:" + tenantId + ":" + UUID.randomUUID());
        return toResponse(inventoryItemRepository.save(item));
    }

    @PreAuthorize("hasAuthority('TENANT:INVENTORY:QR')")
    @Transactional
    public InventoryItemResponse updateStatus(String qrCode, UpdateInventoryStatusRequest request) {
        UUID tenantId = tenantGuard.requireTenantId();
        ensureEnabled(tenantId);

        InventoryItem item = inventoryItemRepository.findByTenantIdAndQrCode(tenantId, qrCode)
            .orElseThrow(() -> new NotFoundException("Inventory item not found"));

        try {
            item.setStatus(InventoryItemStatus.valueOf(request.status().toUpperCase()));
        } catch (IllegalArgumentException ex) {
            throw new BadRequestException("Invalid inventory status");
        }

        return toResponse(inventoryItemRepository.save(item));
    }

    private InventoryItemResponse toResponse(InventoryItem item) {
        return new InventoryItemResponse(item.getId(), item.getSku(), item.getQrCode(), item.getStatus().name());
    }

    private void ensureEnabled(UUID tenantId) {
        if (!subscriptionService.hasPanelAccess(tenantId)) {
            throw new BadRequestException("Tenant subscription is not active");
        }
        if (!featureFlagService.isEnabled(tenantId, FLAG_KEY)) {
            throw new BadRequestException("Feature inventory.qr is disabled for this tenant");
        }
    }
}
