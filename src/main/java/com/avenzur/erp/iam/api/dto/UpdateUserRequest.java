package com.avenzur.erp.iam.api.dto;

import java.util.Set;
import java.util.UUID;

public record UpdateUserRequest(
        String email,
        String password,
        String fullName,
        String phoneNumber,
        UUID branchId,
        Boolean active,
        Set<UUID> roleIds
) {}
