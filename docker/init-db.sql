-- Creates a demo tenant database alongside the central DB.
-- The central DB (erp_central) is created by the POSTGRES_DB env var.
CREATE DATABASE tenant_demo;
GRANT ALL PRIVILEGES ON DATABASE tenant_demo TO erp_user;
