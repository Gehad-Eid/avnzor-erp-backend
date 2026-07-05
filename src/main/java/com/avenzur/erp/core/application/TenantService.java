package com.avenzur.erp.core.application;

import com.avenzur.erp.core.api.dto.CreateTenantRequest;
import com.avenzur.erp.core.api.dto.TenantResponse;
import com.avenzur.erp.core.infrastructure.multitenancy.TenantDataSourceProperties;
import com.avenzur.erp.core.infrastructure.multitenancy.TenantRoutingDataSource;
import com.zaxxer.hikari.HikariDataSource;
import jakarta.persistence.EntityNotFoundException;
import org.flywaydb.core.Flyway;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.Statement;
import java.util.List;
import java.util.UUID;

@Service
public class TenantService {

    private static final Logger log = LoggerFactory.getLogger(TenantService.class);

    private final JdbcClient centralJdbc;
    private final HikariDataSource centralDataSource;
    private final TenantDataSourceProperties tenantProps;
    private final DataSource primaryDataSource;

    public TenantService(JdbcClient centralJdbc,
                         HikariDataSource centralDataSource,
                         TenantDataSourceProperties tenantProps,
                         @Qualifier("dataSource") DataSource primaryDataSource) {
        this.centralJdbc = centralJdbc;
        this.centralDataSource = centralDataSource;
        this.tenantProps = tenantProps;
        this.primaryDataSource = primaryDataSource;
    }

    public TenantResponse createTenant(CreateTenantRequest request) {
        UUID tenantId = UUID.randomUUID();
        String dbName = "tenant_" + tenantId.toString().replace("-", "");

        createTenantDatabase(dbName);

        centralJdbc.sql("""
                INSERT INTO tenants (id, slug, name, db_name, status, created_at, updated_at)
                VALUES (?::uuid, ?, ?, ?, 'ACTIVE', NOW(), NOW())
                """)
                .param(tenantId.toString())
                .param(request.slug())
                .param(request.name())
                .param(dbName)
                .update();

        runTenantMigrations(dbName);
        if (primaryDataSource instanceof TenantRoutingDataSource routing) {
            routing.addTenant(dbName);
        }

        log.info("Tenant provisioned: {} ({})", request.name(), dbName);
        return new TenantResponse(tenantId, request.slug(), request.name(), dbName, "ACTIVE");
    }

    public List<TenantResponse> listTenants() {
        return centralJdbc.sql("SELECT id, slug, name, db_name, status FROM tenants ORDER BY created_at")
                .query((rs, rowNum) -> new TenantResponse(
                        UUID.fromString(rs.getString("id")),
                        rs.getString("slug"),
                        rs.getString("name"),
                        rs.getString("db_name"),
                        rs.getString("status")
                ))
                .list();
    }

    public TenantResponse getTenant(UUID tenantId) {
        return centralJdbc.sql("SELECT id, slug, name, db_name, status FROM tenants WHERE id = ?::uuid")
                .param(tenantId.toString())
                .query((rs, rowNum) -> new TenantResponse(
                        UUID.fromString(rs.getString("id")),
                        rs.getString("slug"),
                        rs.getString("name"),
                        rs.getString("db_name"),
                        rs.getString("status")
                ))
                .optional()
                .orElseThrow(() -> new EntityNotFoundException("Tenant not found: " + tenantId));
    }

    private void createTenantDatabase(String dbName) {
        log.info("Creating database: {}", dbName);
        // CREATE DATABASE cannot run inside a transaction, so we use a raw connection with autocommit
        try (Connection conn = centralDataSource.getConnection()) {
            conn.setAutoCommit(true);
            try (Statement stmt = conn.createStatement()) {
                // Check existence first
                var rs = stmt.executeQuery(
                        "SELECT 1 FROM pg_database WHERE datname = '" + dbName + "'");
                if (rs.next()) {
                    log.info("Database {} already exists, skipping creation", dbName);
                    return;
                }
                stmt.execute("CREATE DATABASE " + dbName);
                log.info("Database {} created", dbName);
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to create tenant database: " + dbName, e);
        }
    }

    private void runTenantMigrations(String dbName) {
        Flyway.configure()
                .dataSource(tenantProps.getUrlPrefix() + dbName,
                        tenantProps.getUsername(),
                        tenantProps.getPassword())
                .locations("classpath:db/tenant")
                .baselineOnMigrate(true)
                .load()
                .migrate();
    }
}
