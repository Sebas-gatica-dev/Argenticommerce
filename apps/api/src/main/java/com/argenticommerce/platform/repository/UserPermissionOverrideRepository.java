package com.argenticommerce.platform.repository;

import com.argenticommerce.platform.domain.UserPermissionOverride;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserPermissionOverrideRepository extends JpaRepository<UserPermissionOverride, Long> {
    List<UserPermissionOverride> findByUserId(UUID userId);

    Optional<UserPermissionOverride> findByUserIdAndPermissionCode(UUID userId, String permissionCode);
}
