package com.avenzur.erp.iam.domain.repository;

import com.avenzur.erp.iam.domain.model.Permission;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public interface PermissionRepository extends JpaRepository<Permission, UUID> {

    Optional<Permission> findByModuleAndAction(String module, String action);

    List<Permission> findByModule(String module);

    List<Permission> findByIdIn(Set<UUID> ids);
}
