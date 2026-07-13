package com.argenticommerce.platform.repository;

import com.argenticommerce.platform.domain.Tenant;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TenantRepository extends JpaRepository<Tenant, UUID> {
    Optional<Tenant> findBySlug(String slug);

    Optional<Tenant> findBySlugAndActiveTrue(String slug);
}
