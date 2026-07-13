package com.argenticommerce.platform.web;

import com.argenticommerce.platform.dto.BulkPriceAdjustmentRequest;
import com.argenticommerce.platform.dto.BulkVisibilityRequest;
import com.argenticommerce.platform.dto.ProductResponse;
import com.argenticommerce.platform.dto.ProductUpsertRequest;
import com.argenticommerce.platform.service.ProductService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tenant/products")
public class TenantProductController {

    private final ProductService productService;

    public TenantProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public List<ProductResponse> list() {
        return productService.listTenantProducts();
    }

    @PostMapping
    public ProductResponse create(@Valid @RequestBody ProductUpsertRequest request) {
        return productService.create(request);
    }

    @PutMapping("/{productId}")
    public ProductResponse update(@PathVariable UUID productId, @Valid @RequestBody ProductUpsertRequest request) {
        return productService.update(productId, request);
    }

    @DeleteMapping("/{productId}")
    public void delete(@PathVariable UUID productId) {
        productService.delete(productId);
    }

    @PostMapping("/bulk/price-adjust")
    public Map<String, Integer> bulkPriceAdjust(@Valid @RequestBody BulkPriceAdjustmentRequest request) {
        return Map.of("updated", productService.bulkAdjustPrice(request));
    }

    @PostMapping("/bulk/visibility")
    public Map<String, Integer> bulkVisibility(@Valid @RequestBody BulkVisibilityRequest request) {
        return Map.of("updated", productService.bulkVisibility(request));
    }
}