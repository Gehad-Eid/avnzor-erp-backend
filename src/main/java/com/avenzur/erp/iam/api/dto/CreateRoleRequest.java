package com.avenzur.erp.iam.api.dto;

import jakarta.validation.constraints.NotBlank;

import java.util.Set;
import java.util.UUID;

public record CreateRoleRequest(
        @NotBlank(message = "Role name is required")
        String name,

        String description,

        Set<UUID> permissionIds
) {}
