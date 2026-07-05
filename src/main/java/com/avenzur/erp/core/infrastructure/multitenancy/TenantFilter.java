package com.avenzur.erp.core.infrastructure.multitenancy;

import com.avenzur.erp.core.TenantContext;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Set;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class TenantFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(TenantFilter.class);
    private static final String TENANT_HEADER = "X-Tenant-Id";

    private static final Set<String> TENANT_FREE_PATHS = Set.of(
            "/v1/tenants",
            "/actuator"
    );

    private final JdbcClient centralJdbc;

    public TenantFilter(@Qualifier("centralJdbc") JdbcClient centralJdbc) {
        this.centralJdbc = centralJdbc;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        try {
            String path = request.getRequestURI();
            if (isTenantFree(path)) {
                filterChain.doFilter(request, response);
                return;
            }

            String tenantId = request.getHeader(TENANT_HEADER);
            if (tenantId == null || tenantId.isBlank()) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Missing " + TENANT_HEADER + " header");
                return;
            }

            String dbName = resolveTenantDbName(tenantId);
            if (dbName == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "Unknown tenant: " + tenantId);
                return;
            }

            TenantContext.setCurrentTenant(dbName);
            log.debug("Tenant resolved: {} -> {}", tenantId, dbName);
            filterChain.doFilter(request, response);
        } finally {
            TenantContext.clear();
        }
    }

    private String resolveTenantDbName(String tenantId) {
        return centralJdbc.sql("SELECT db_name FROM tenants WHERE id = ?::uuid AND status = 'ACTIVE'")
                .param(tenantId)
                .query(String.class)
                .optional()
                .orElse(null);
    }

    private boolean isTenantFree(String path) {
        return TENANT_FREE_PATHS.stream().anyMatch(path::startsWith);
    }
}
