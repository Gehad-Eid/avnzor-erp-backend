package com.avenzur.erp.iam.api.dto;

import java.time.Instant;

public record TokenRefreshResponse(
        String accessToken,
        String refreshToken,
        Instant refreshTokenExpiresAt
) {}
