package com.argenticommerce.platform.web;

import com.argenticommerce.platform.dto.LayoutUpdateRequest;
import com.argenticommerce.platform.dto.StoreLayoutResponse;
import com.argenticommerce.platform.service.LayoutService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tenant/layout")
public class TenantLayoutController {

    private final LayoutService layoutService;

    public TenantLayoutController(LayoutService layoutService) {
        this.layoutService = layoutService;
    }

    @GetMapping("/home")
    public StoreLayoutResponse home() {
        return layoutService.tenantHomeLayout();
    }

    @PutMapping("/home")
    public StoreLayoutResponse updateHome(@Valid @RequestBody LayoutUpdateRequest request) {
        return layoutService.updateTenantHome(request);
    }
}