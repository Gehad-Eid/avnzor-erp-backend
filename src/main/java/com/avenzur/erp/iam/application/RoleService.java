package com.avenzur.erp.iam.application;

import com.avenzur.erp.iam.api.dto.CreateRoleRequest;
import com.avenzur.erp.iam.api.dto.PermissionResponse;
import com.avenzur.erp.iam.api.dto.RoleResponse;
import com.avenzur.erp.iam.api.dto.UpdateRoleRequest;
import com.avenzur.erp.iam.domain.model.Permission;
import com.avenzur.erp.iam.domain.model.Role;
import com.avenzur.erp.iam.domain.repository.PermissionRepository;
import com.avenzur.erp.iam.domain.repository.RoleRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
public class RoleService {

    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;

    public RoleService(RoleRepository roleRepository, PermissionRepository permissionRepository) {
        this.roleRepository = roleRepository;
        this.permissionRepository = permissionRepository;
    }

    @Transactional
    public RoleResponse createRole(CreateRoleRequest request) {
        if (roleRepository.existsByName(request.name())) {
            throw new IllegalArgumentException("Role already exists: " + request.name());
        }

        Role role = new Role(request.name(), request.description(), false);

        if (request.permissionIds() != null && !request.permissionIds().isEmpty()) {
            Set<Permission> permissions = new HashSet<>(
                    permissionRepository.findByIdIn(request.permissionIds()));
            role.setPermissions(permissions);
        }

        role = roleRepository.save(role);
        return toResponse(role);
    }

    @Transactional
    public RoleResponse updateRole(UUID roleId, UpdateRoleRequest request) {
        Role role = roleRepository.findById(roleId)
                .orElseThrow(() -> new EntityNotFoundException("Role not found: " + roleId));

        if (role.isSystemRole()) {
            throw new IllegalStateException("Cannot modify a system role");
        }

        if (request.name() != null) {
            role.setName(request.name());
        }
        if (request.description() != null) {
            role.setDescription(request.description());
        }
        if (request.permissionIds() != null) {
            Set<Permission> permissions = new HashSet<>(
                    permissionRepository.findByIdIn(request.permissionIds()));
            role.setPermissions(permissions);
        }

        role = roleRepository.save(role);
        return toResponse(role);
    }

    @Transactional(readOnly = true)
    public List<RoleResponse> listRoles() {
        return roleRepository.findByDeletedFalse().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public RoleResponse getRole(UUID roleId) {
        Role role = roleRepository.findById(roleId)
                .orElseThrow(() -> new EntityNotFoundException("Role not found: " + roleId));
        return toResponse(role);
    }

    @Transactional(readOnly = true)
    public List<PermissionResponse> listPermissions() {
        return permissionRepository.findAll().stream()
                .map(p -> new PermissionResponse(p.getId(), p.getModule(), p.getAction(), p.getDescription()))
                .toList();
    }

    @Transactional
    public void deleteRole(UUID roleId) {
        Role role = roleRepository.findById(roleId)
                .orElseThrow(() -> new EntityNotFoundException("Role not found: " + roleId));
        if (role.isSystemRole()) {
            throw new IllegalStateException("Cannot delete a system role");
        }
        role.softDelete();
        roleRepository.save(role);
    }

    private RoleResponse toResponse(Role role) {
        var permissions = role.getPermissions().stream()
                .map(p -> new PermissionResponse(p.getId(), p.getModule(), p.getAction(), p.getDescription()))
                .toList();
        return new RoleResponse(
                role.getId(),
                role.getName(),
                role.getDescription(),
                role.isSystemRole(),
                permissions
        );
    }
}
