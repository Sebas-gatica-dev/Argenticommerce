package com.argenticommerce.platform.repository;

import com.argenticommerce.platform.domain.Product;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductRepository extends JpaRepository<Product, UUID> {
    List<Product> findByTenantId(UUID tenantId);

    List<Product> findByTenantIdAndVisibleTrue(UUID tenantId);

    long countByTenantId(UUID tenantId);

    boolean existsByTenantIdAndName(UUID tenantId, String name);

    Optional<Product> findByIdAndTenantId(UUID id, UUID tenantId);

    @Modifying
    @Query("update Product p set p.currentPrice = p.currentPrice * :factor, p.visible = p.visible where p.tenantId = :tenantId and (:category is null or p.category = :category) and (:tag is null or p.tagsCsv like concat('%', :tag, '%'))")
    int bulkAdjustPrice(
        @Param("tenantId") UUID tenantId,
        @Param("factor") java.math.BigDecimal factor,
        @Param("category") String category,
        @Param("tag") String tag
    );

    @Modifying
    @Query("update Product p set p.visible = :visible where p.tenantId = :tenantId and (:category is null or p.category = :category) and (:tag is null or p.tagsCsv like concat('%', :tag, '%'))")
    int bulkSetVisibility(
        @Param("tenantId") UUID tenantId,
        @Param("visible") boolean visible,
        @Param("category") String category,
        @Param("tag") String tag
    );
}
