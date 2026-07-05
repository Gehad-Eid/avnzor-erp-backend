package com.avenzur.erp.core.infrastructure.config;

import com.avenzur.erp.core.infrastructure.multitenancy.CentralDataSourceProperties;
import com.avenzur.erp.core.infrastructure.multitenancy.TenantDataSourceProperties;
import org.flywaydb.core.Flyway;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.simple.JdbcClient;

import java.util.List;

@Configuration
public class FlywayConfig {

    private static final Logger log = LoggerFactory.getLogger(FlywayConfig.class);

    @Bean
    @Order(100)
    CommandLineRunner flyway(JdbcClient centralJdbc,
                             CentralDataSourceProperties centralProps,
                             TenantDataSourceProperties tenantProps) {
        return args -> {
            migrateCentralDb(centralProps);
            migrateTenantDbs(centralJdbc, tenantProps);
        };
    }

    private void migrateCentralDb(CentralDataSourceProperties props) {
        log.info("Running Flyway on central database...");
        Flyway.configure()
                .dataSource(props.getUrl(), props.getUsername(), props.getPassword())
                .locations("classpath:db/central")
                .baselineOnMigrate(true)
                .load()
                .migrate();
        log.info("Central database migration complete.");
    }

    private void migrateTenantDbs(JdbcClient centralJdbc, TenantDataSourceProperties tenantProps) {
        List<String> dbNames = centralJdbc
                .sql("SELECT db_name FROM tenants WHERE status = 'ACTIVE'")
                .query(String.class)
                .list();

        if (dbNames.isEmpty()) {
            log.info("No active tenants found. Skipping tenant migrations.");
            return;
        }

        for (String dbName : dbNames) {
            log.info("Running Flyway on tenant database: {}", dbName);
            try {
                var flyway = Flyway.configure()
                        .dataSource(tenantProps.getUrlPrefix() + dbName,
                                tenantProps.getUsername(),
                                tenantProps.getPassword())
                        .locations("classpath:db/tenant")
                        .baselineOnMigrate(true)
                        .load();
                flyway.repair();
                flyway.migrate();
                log.info("Tenant {} migration complete.", dbName);
            } catch (Exception e) {
                log.error("Flyway migration failed for tenant: {}", dbName, e);
            }
        }
    }
}
