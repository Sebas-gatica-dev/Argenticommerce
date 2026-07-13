package com.argenticommerce.platform.web;

import com.argenticommerce.platform.dto.CreateOrderRequest;
import com.argenticommerce.platform.dto.CreateOrderResponse;
import com.argenticommerce.platform.dto.ProductResponse;
import com.argenticommerce.platform.dto.StoreLayoutResponse;
import com.argenticommerce.platform.service.LayoutService;
import com.argenticommerce.platform.service.OrderService;
import com.argenticommerce.platform.service.ProductService;
import com.argenticommerce.platform.service.TenantService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/public/t/{tenantSlug}")
public class StorefrontController {

    private final TenantService tenantService;
    private final LayoutService layoutService;
    private final ProductService productService;
    private final OrderService orderService;

    public StorefrontController(TenantService tenantService, LayoutService layoutService, ProductService productService, OrderService orderService) {
        this.tenantService = tenantService;
        this.layoutService = layoutService;
        this.productService = productService;
        this.orderService = orderService;
    }

    @GetMapping("/home")
    public StoreLayoutResponse home(@PathVariable String tenantSlug) {
        return layoutService.publicHomeLayout(tenantSlug);
    }

    @GetMapping("/products")
    public List<ProductResponse> products(@PathVariable String tenantSlug) {
        return productService.listPublicProducts(tenantService.getBySlug(tenantSlug).getId());
    }

    @PostMapping("/checkout")
    public CreateOrderResponse checkout(@PathVariable String tenantSlug, @Valid @RequestBody CreateOrderRequest request) {
        return orderService.createCheckout(tenantSlug, request);
    }
}