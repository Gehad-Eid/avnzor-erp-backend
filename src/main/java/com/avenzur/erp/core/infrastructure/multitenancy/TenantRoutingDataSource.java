package com.avenzur.erp.core.infrastructure.multitenancy;

import com.avenzur.erp.core.TenantContext;
import com.zaxxer.hikari.HikariDataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.datasource.AbstractDataSource;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Routes JDBC connections to the correct tenant database based on {@link TenantContext}.
 * DataSources are created lazily on first access and cached.
 */
public class TenantRoutingDataSource extends AbstractDataSource {

    private static final Logger log = LoggerFactory.getLogger(TenantRoutingDataSource.class);

    private final ConcurrentMap<String, DataSource> dataSourceCache = new ConcurrentHashMap<>();
    private final TenantDataSourceProperties properties;
    private final DataSource fallbackDataSource;

    public TenantRoutingDataSource(TenantDataSourceProperties properties, DataSource fallbackDataSource) {
        this.properties = properties;
        this.fallbackDataSource = fallbackDataSource;
    }

    @Override
    public Connection getConnection() throws SQLException {
        return resolveDataSource().getConnection();
    }

    @Override
    public Connection getConnection(String username, String password) throws SQLException {
        return resolveDataSource().getConnection(username, password);
    }

    private DataSource resolveDataSource() {
        String tenantDbName = TenantContext.getCurrentTenant();
        if (tenantDbName == null) {
            return fallbackDataSource;
        }
        return dataSourceCache.computeIfAbsent(tenantDbName, this::createDataSource);
    }

    private DataSource createDataSource(String tenantDbName) {
        log.info("Creating DataSource for tenant: {}", tenantDbName);
        var ds = new HikariDataSource();
        ds.setJdbcUrl(properties.getUrlPrefix() + tenantDbName);
        ds.setUsername(properties.getUsername());
        ds.setPassword(properties.getPassword());
        ds.setMaximumPoolSize(properties.getHikari().getMaximumPoolSize());
        ds.setMinimumIdle(properties.getHikari().getMinimumIdle());
        ds.setPoolName("tenant-" + tenantDbName);
        return ds;
    }

    /**
     * Evicts a tenant DataSource from the cache and closes its pool.
     * Used during tenant deprovisioning or connection rotation.
     */
    public void evict(String tenantDbName) {
        DataSource removed = dataSourceCache.remove(tenantDbName);
        if (removed instanceof HikariDataSource hds) {
            hds.close();
        }
    }

    /** Pre-warms the cache for a known tenant database name. */
    public void addTenant(String tenantDbName) {
        dataSourceCache.computeIfAbsent(tenantDbName, this::createDataSource);
    }
}
