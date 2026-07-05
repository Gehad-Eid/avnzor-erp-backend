package com.avenzur.erp.iam.infrastructure.security;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "jwt")
@Getter
@Setter
public class JwtProperties {

    private String secret;
    private long accessTokenExpirationMs = 900_000;       // 15 min
    private long refreshTokenExpirationMs = 604_800_000;  // 7 days
}
