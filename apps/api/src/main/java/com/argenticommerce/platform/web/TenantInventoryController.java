package com.argenticommerce.platform.web;

import com.argenticommerce.platform.dto.CreateInventoryItemRequest;
import com.argenticommerce.platform.dto.InventoryItemResponse;
import com.argenticommerce.platform.dto.UpdateInventoryStatusRequest;
import com.argenticommerce.platform.service.InventoryQrService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tenant/inventory/qr")
public class TenantInventoryController {

    private final InventoryQrService inventoryQrService;

    public TenantInventoryController(InventoryQrService inventoryQrService) {
        this.inventoryQrService = inventoryQrService;
    }

    @GetMapping
    public List<InventoryItemResponse> list() {
        return inventoryQrService.list();
    }

    @PostMapping
    public InventoryItemResponse create(@Valid @RequestBody CreateInventoryItemRequest request) {
        return inventoryQrService.create(request.sku());
    }

    @PutMapping("/{qrCode}")
    public InventoryItemResponse update(@PathVariable String qrCode, @Valid @RequestBody UpdateInventoryStatusRequest request) {
        return inventoryQrService.updateStatus(qrCode, request);
    }
}