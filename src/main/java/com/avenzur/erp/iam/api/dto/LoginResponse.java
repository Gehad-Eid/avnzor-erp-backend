package com.avenzur.erp.iam.api.dto;

import java.time.Instant;
import java.util.UUID;

public record LoginResponse(
        String accessToken,
        String refreshToken,
        Instant refreshTokenExpiresAt,
        UUID userId,
        String username,
        String fullName
) {}
