package com.avenzur.erp.iam.api.dto;

import java.util.List;
import java.util.UUID;

public record RoleResponse(
        UUID id,
        String name,
        String description,
        boolean systemRole,
        List<PermissionResponse> permissions
) {}
