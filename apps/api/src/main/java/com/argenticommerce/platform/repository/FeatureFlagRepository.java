package com.argenticommerce.platform.repository;

import com.argenticommerce.platform.domain.FeatureFlag;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FeatureFlagRepository extends JpaRepository<FeatureFlag, Long> {
    List<FeatureFlag> findByTenantId(UUID tenantId);
    Optional<FeatureFlag> findByTenantIdAndKey(UUID tenantId, String key);
}