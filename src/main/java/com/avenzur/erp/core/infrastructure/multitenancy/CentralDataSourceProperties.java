package com.avenzur.erp.core.infrastructure.multitenancy;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "erp.central")
@Getter
@Setter
public class CentralDataSourceProperties {

    private String url;
    private String username;
    private String password;
    private HikariProperties hikari = new HikariProperties();

    @Getter
    @Setter
    public static class HikariProperties {
        private int maximumPoolSize = 5;
        private int minimumIdle = 1;
    }
}
