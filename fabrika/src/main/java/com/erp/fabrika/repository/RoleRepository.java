package com.erp.fabrika.repository;

import com.erp.fabrika.entity.Role;
import com.erp.fabrika.entity.RoleName;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoleRepository extends JpaRepository<Role, Long> {

    Optional<Role> findByName(RoleName name);
}
