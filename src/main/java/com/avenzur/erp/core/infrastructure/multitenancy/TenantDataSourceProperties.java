package com.avenzur.erp.core.infrastructure.multitenancy;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "erp.tenant")
@Getter
@Setter
public class TenantDataSourceProperties {

    private String urlPrefix;
    private String username;
    private String password;
    private HikariProperties hikari = new HikariProperties();

    @Getter
    @Setter
    public static class HikariProperties {
        private int maximumPoolSize = 10;
        private int minimumIdle = 2;
    }
}
