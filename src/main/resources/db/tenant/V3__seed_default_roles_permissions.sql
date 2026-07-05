-- Seed permissions for all planned modules
INSERT INTO permissions (module, action, description) VALUES
    -- Users
    ('users',      'create',  'Create users'),
    ('users',      'view',    'View users'),
    ('users',      'update',  'Update users'),
    ('users',      'delete',  'Delete users'),
    -- Roles
    ('roles',      'create',  'Create roles'),
    ('roles',      'view',    'View roles'),
    ('roles',      'update',  'Update roles'),
    ('roles',      'delete',  'Delete roles'),
    -- Products (catalog)
    ('products',   'create',  'Create products'),
    ('products',   'view',    'View products'),
    ('products',   'update',  'Update products'),
    ('products',   'delete',  'Delete products'),
    ('products',   'import',  'Import products via CSV'),
    -- Inventory
    ('inventory',  'view',    'View inventory and stock levels'),
    ('inventory',  'adjust',  'Adjust inventory manually'),
    ('inventory',  'transfer','Create inter-branch transfers'),
    -- Sales (POS)
    ('sales',      'create',  'Create sales'),
    ('sales',      'view',    'View sales'),
    ('sales',      'return',  'Process sale returns'),
    ('sales',      'void',    'Void sales'),
    -- Purchasing
    ('purchases',  'create',  'Create purchase orders'),
    ('purchases',  'view',    'View purchase orders'),
    ('purchases',  'approve', 'Approve purchase orders'),
    ('purchases',  'receive', 'Receive goods against POs'),
    -- Accounting
    ('accounting', 'view',    'View chart of accounts and journals'),
    ('accounting', 'post',    'Post manual journal entries'),
    ('accounting', 'reports', 'Generate financial reports'),
    -- Customers
    ('customers',  'create',  'Create customers'),
    ('customers',  'view',    'View customers'),
    ('customers',  'update',  'Update customers'),
    -- Settings
    ('settings',   'view',    'View tenant settings'),
    ('settings',   'update',  'Update tenant settings');

-- Seed Admin role with all permissions
INSERT INTO roles (name, description, is_system_role)
VALUES ('ADMIN', 'Full system access', TRUE);

INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM roles r, permissions p
WHERE r.name = 'ADMIN';

-- Seed Pharmacist role with POS-relevant permissions
INSERT INTO roles (name, description, is_system_role)
VALUES ('PHARMACIST', 'Point-of-sale and inventory access', TRUE);

INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM roles r, permissions p
WHERE r.name = 'PHARMACIST'
  AND (p.module || '.' || p.action) IN (
    'sales.create', 'sales.view', 'sales.return',
    'products.view',
    'inventory.view',
    'customers.create', 'customers.view', 'customers.update'
  );

-- Seed default admin user (password: "password123" bcrypt-hashed)
-- IMPORTANT: Change this password immediately after first login
INSERT INTO users (username, email, password_hash, full_name, is_active)
VALUES ('admin', 'admin@localhost', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'System Administrator', TRUE);

INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id
FROM users u, roles r
WHERE u.username = 'admin' AND r.name = 'ADMIN';
