package com.avenzur.erp.core;

/**
 * Holds the current tenant identifier for the duration of an HTTP request.
 * The value is the tenant's database name (e.g. "tenant_demo").
 */
public final class TenantContext {

    private static final ThreadLocal<String> CURRENT_TENANT = new ThreadLocal<>();

    private TenantContext() {}

    public static String getCurrentTenant() {
        return CURRENT_TENANT.get();
    }

    public static void setCurrentTenant(String tenantDbName) {
        CURRENT_TENANT.set(tenantDbName);
    }

    public static void clear() {
        CURRENT_TENANT.remove();
    }
}
