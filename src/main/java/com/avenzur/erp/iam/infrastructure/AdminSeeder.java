package com.avenzur.erp.iam.infrastructure;

import com.avenzur.erp.core.TenantContext;
import com.avenzur.erp.core.infrastructure.multitenancy.TenantDataSourceProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Ensures every tenant has an admin user with a properly encoded password.
 * Uses direct JDBC to avoid JPA session issues during startup.
 */
@Component
@Order(200)
public class AdminSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminSeeder.class);
    private static final String DEFAULT_ADMIN_PASSWORD = "admin123";

    private final JdbcClient centralJdbc;
    private final TenantDataSourceProperties tenantProps;
    private final PasswordEncoder passwordEncoder;

    public AdminSeeder(JdbcClient centralJdbc,
                       TenantDataSourceProperties tenantProps,
                       PasswordEncoder passwordEncoder) {
        this.centralJdbc = centralJdbc;
        this.tenantProps = tenantProps;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        List<String> dbNames = centralJdbc
                .sql("SELECT db_name FROM tenants WHERE status = 'ACTIVE'")
                .query(String.class)
                .list();

        String encodedPassword = passwordEncoder.encode(DEFAULT_ADMIN_PASSWORD);

        for (String dbName : dbNames) {
            try {
                var tenantJdbc = JdbcClient.create(
                        new org.springframework.jdbc.datasource.DriverManagerDataSource(
                                tenantProps.getUrlPrefix() + dbName,
                                tenantProps.getUsername(),
                                tenantProps.getPassword()));

                int updated = tenantJdbc.sql(
                        "UPDATE users SET password_hash = ? WHERE username = 'admin'")
                        .param(encodedPassword)
                        .update();

                if (updated > 0) {
                    log.info("Admin password updated for tenant: {}", dbName);
                }
            } catch (Exception e) {
                log.error("Failed to seed admin for tenant {}", dbName, e);
            }
        }
    }
}
