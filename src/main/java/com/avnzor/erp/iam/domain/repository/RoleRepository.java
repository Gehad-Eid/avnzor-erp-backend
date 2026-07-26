package com.avnzor.erp.iam.domain.repository;

import com.avnzor.erp.iam.domain.model.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RoleRepository extends JpaRepository<Role, UUID> {

    Optional<Role> findByNameAndDeletedFalse(String name);

    List<Role> findByDeletedFalse();

    boolean existsByName(String name);
}
