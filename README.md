# Avenzur ERP Backend

Multi-tenant pharmacy ERP system built with Java 21, Spring Boot 3.3, Spring Modulith, and PostgreSQL (database-per-tenant).

## Prerequisites

- Java 21+
- Maven 3.9+
- Docker & Docker Compose

## Quick Start

```bash
# 1. Start PostgreSQL
docker compose up -d

# 2. Build and run
./mvnw spring-boot:run
```

The app starts on `http://localhost:8080`.

## First Steps

**1. Create a tenant:**
```bash
curl -X POST http://localhost:8080/v1/tenants \
  -H "Content-Type: application/json" \
  -d '{"name": "Rawabi Pharmacy", "slug": "rawabi"}'
```

**2. Login (use the tenant ID from step 1):**
```bash
curl -X POST http://localhost:8080/v1/auth/login \
  -H "Content-Type: application/json" \
  -H "X-Tenant-Id: <tenant-uuid>" \
  -d '{"username": "admin", "password": "changeme"}'
```

**3. Use the access token for authenticated requests:**
```bash
curl http://localhost:8080/v1/users \
  -H "Authorization: Bearer <access-token>" \
  -H "X-Tenant-Id: <tenant-uuid>"
```

## Architecture

- **Multi-tenancy:** Database-per-tenant with `X-Tenant-Id` header routing
- **Modules:** Spring Modulith enforces module boundaries
- **Auth:** JWT access tokens + refresh tokens with family-based rotation
- **Migrations:** Flyway runs on central DB and all tenant DBs at startup

## Project Structure

```
src/main/java/com/avenzur/erp/
  core/          # Multi-tenancy, tenant management, settings
  iam/           # Users, roles, permissions, JWT auth
  catalog/       # Products, categories (planned)
  inventory/     # Stock, warehouses, batches (planned)
  sales/         # POS, sales, returns (planned)
  purchasing/    # Purchase orders, suppliers (planned)
  accounting/    # Chart of accounts, journals (planned)
```
