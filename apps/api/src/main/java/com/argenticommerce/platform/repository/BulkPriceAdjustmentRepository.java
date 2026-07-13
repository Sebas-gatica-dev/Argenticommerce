package com.argenticommerce.platform.repository;

import com.argenticommerce.platform.domain.BulkPriceAdjustment;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BulkPriceAdjustmentRepository extends JpaRepository<BulkPriceAdjustment, UUID> {
}