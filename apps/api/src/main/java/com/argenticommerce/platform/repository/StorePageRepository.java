package com.argenticommerce.platform.repository;

import com.argenticommerce.platform.domain.StorePage;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StorePageRepository extends JpaRepository<StorePage, UUID> {
    Optional<StorePage> findByTenantIdAndSlug(UUID tenantId, String slug);
}