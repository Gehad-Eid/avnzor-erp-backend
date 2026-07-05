package com.avenzur.erp.iam.api.dto;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record UserResponse(
        UUID id,
        String username,
        String email,
        String fullName,
        String phoneNumber,
        boolean active,
        UUID branchId,
        List<String> roles,
        Instant createdAt,
        Instant updatedAt
) {}
