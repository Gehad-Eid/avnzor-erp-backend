package com.avenzur.erp.iam.api.dto;

import java.util.Set;
import java.util.UUID;

public record UpdateRoleRequest(
        String name,
        String description,
        Set<UUID> permissionIds
) {}
