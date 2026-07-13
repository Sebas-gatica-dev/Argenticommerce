package com.argenticommerce.platform.service;

import com.argenticommerce.platform.domain.BulkPriceAdjustment;
import com.argenticommerce.platform.domain.Product;
import com.argenticommerce.platform.dto.BulkPriceAdjustmentRequest;
import com.argenticommerce.platform.dto.BulkVisibilityRequest;
import com.argenticommerce.platform.dto.ProductResponse;
import com.argenticommerce.platform.dto.ProductUpsertRequest;
import com.argenticommerce.platform.exception.ForbiddenException;
import com.argenticommerce.platform.exception.NotFoundException;
import com.argenticommerce.platform.repository.BulkPriceAdjustmentRepository;
import com.argenticommerce.platform.repository.ProductRepository;
import com.argenticommerce.platform.tenant.TenantGuard;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final BulkPriceAdjustmentRepository bulkPriceAdjustmentRepository;
    private final CsvMapper csvMapper;
    private final TenantGuard tenantGuard;
    private final SubscriptionService subscriptionService;

    public ProductService(
        ProductRepository productRepository,
        BulkPriceAdjustmentRepository bulkPriceAdjustmentRepository,
        CsvMapper csvMapper,
        TenantGuard tenantGuard,
        SubscriptionService subscriptionService
    ) {
        this.productRepository = productRepository;
        this.bulkPriceAdjustmentRepository = bulkPriceAdjustmentRepository;
        this.csvMapper = csvMapper;
        this.tenantGuard = tenantGuard;
        this.subscriptionService = subscriptionService;
    }

    @PreAuthorize("hasAuthority('TENANT:PRODUCT:READ')")
    public List<ProductResponse> listTenantProducts() {
        UUID tenantId = tenantGuard.requireTenantId();
        assertPanelAccess(tenantId);
        return productRepository.findByTenantId(tenantId).stream().map(this::toResponse).toList();
    }

    public List<ProductResponse> listPublicProducts(UUID tenantId) {
        return productRepository.findByTenantIdAndVisibleTrue(tenantId).stream().map(this::toResponse).toList();
    }

    @PreAuthorize("hasAuthority('TENANT:PRODUCT:WRITE')")
    @Transactional
    public ProductResponse create(ProductUpsertRequest request) {
        UUID tenantId = tenantGuard.requireTenantId();
        assertPanelAccess(tenantId);
        Product product = new Product();
        apply(request, product);
        product.setTenantId(tenantId);
        product = productRepository.save(product);
        return toResponse(product);
    }

    @PreAuthorize("hasAuthority('TENANT:PRODUCT:WRITE')")
    @Transactional
    public ProductResponse update(UUID productId, ProductUpsertRequest request) {
        UUID tenantId = tenantGuard.requireTenantId();
        assertPanelAccess(tenantId);
        Product product = productRepository.findByIdAndTenantId(productId, tenantId)
            .orElseThrow(() -> new NotFoundException("Product not found"));
        apply(request, product);
        return toResponse(productRepository.save(product));
    }

    @PreAuthorize("hasAuthority('TENANT:PRODUCT:WRITE')")
    @Transactional
    public void delete(UUID productId) {
        UUID tenantId = tenantGuard.requireTenantId();
        assertPanelAccess(tenantId);
        Product product = productRepository.findByIdAndTenantId(productId, tenantId)
            .orElseThrow(() -> new NotFoundException("Product not found"));
        productRepository.delete(product);
    }

    @PreAuthorize("hasAuthority('TENANT:PRICING:BULK')")
    @Transactional
    public int bulkAdjustPrice(BulkPriceAdjustmentRequest request) {
        UUID tenantId = tenantGuard.requireTenantId();
        assertPanelAccess(tenantId);
        BigDecimal factor = BigDecimal.ONE.add(request.percentage().divide(BigDecimal.valueOf(100)));
        int impacted = productRepository.bulkAdjustPrice(tenantId, factor, request.category(), request.tag());

        BulkPriceAdjustment adjustment = new BulkPriceAdjustment();
        adjustment.setTenantId(tenantId);
        adjustment.setFilterType(request.category() != null ? "CATEGORY" : request.tag() != null ? "TAG" : "TENANT");
        adjustment.setFilterValue(request.category() != null ? request.category() : request.tag());
        adjustment.setPercentage(request.percentage());
        adjustment.setCreatedBy(tenantGuard.currentUserId());
        bulkPriceAdjustmentRepository.save(adjustment);

        return impacted;
    }

    @PreAuthorize("hasAuthority('TENANT:PRODUCT:WRITE')")
    @Transactional
    public int bulkVisibility(BulkVisibilityRequest request) {
        UUID tenantId = tenantGuard.requireTenantId();
        assertPanelAccess(tenantId);
        return productRepository.bulkSetVisibility(tenantId, request.visible(), request.category(), request.tag());
    }

    private void assertPanelAccess(UUID tenantId) {
        if (!subscriptionService.hasPanelAccess(tenantId)) {
            throw new ForbiddenException("Tenant subscription is not active");
        }
    }

    private void apply(ProductUpsertRequest request, Product product) {
        product.setName(request.name());
        product.setDescription(request.description());
        product.setBasePrice(request.basePrice());
        product.setCurrentPrice(request.currentPrice());
        product.setStock(request.stock());
        product.setCategory(request.category());
        product.setTagsCsv(csvMapper.encode(request.tags()));
        product.setImageUrlsCsv(csvMapper.encode(request.imageUrls()));
        product.setVisible(request.visible() == null || request.visible());
    }

    private ProductResponse toResponse(Product product) {
        return new ProductResponse(
            product.getId(),
            product.getName(),
            product.getDescription(),
            product.getBasePrice(),
            product.getCurrentPrice(),
            product.getStock(),
            product.isVisible(),
            product.getCategory(),
            csvMapper.decode(product.getTagsCsv()),
            csvMapper.decode(product.getImageUrlsCsv())
        );
    }
}
