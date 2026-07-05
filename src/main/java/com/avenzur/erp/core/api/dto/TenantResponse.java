package com.avenzur.erp.core.api.dto;

import java.util.UUID;

public record TenantResponse(
        UUID id,
        String slug,
        String name,
        String dbName,
        String status
) {}
