CREATE TABLE tenants (
    id          UUID PRIMARY KEY,
    slug        VARCHAR(100) NOT NULL UNIQUE,
    name        VARCHAR(255) NOT NULL,
    db_name     VARCHAR(255) NOT NULL UNIQUE,
    status      VARCHAR(20)  NOT NULL DEFAULT 'ACTIVE',
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE TABLE tenant_configs (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    tenant_id   UUID         NOT NULL REFERENCES tenants(id),
    config_key  VARCHAR(255) NOT NULL,
    config_value TEXT,
    UNIQUE (tenant_id, config_key)
);

CREATE INDEX idx_tenants_status ON tenants(status);
CREATE INDEX idx_tenant_configs_tenant ON tenant_configs(tenant_id);
