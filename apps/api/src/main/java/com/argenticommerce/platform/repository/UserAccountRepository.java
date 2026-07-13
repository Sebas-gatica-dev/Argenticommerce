package com.argenticommerce.platform.repository;

import com.argenticommerce.platform.domain.UserAccount;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserAccountRepository extends JpaRepository<UserAccount, UUID> {
    Optional<UserAccount> findByEmailIgnoreCase(String email);

    List<UserAccount> findByTenantIdAndScope(UUID tenantId, String scope);
}
