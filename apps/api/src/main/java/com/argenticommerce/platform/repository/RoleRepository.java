package com.argenticommerce.platform.repository;

import com.argenticommerce.platform.domain.Role;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoleRepository extends JpaRepository<Role, Long> {
    List<Role> findByCodeIn(Collection<String> codes);
}