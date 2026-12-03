
-- =========================================================
-- STOCKFLOW - V1 INITIAL DATABASE SCHEMA
-- =========================================================

-- 1. ROLES
CREATE TABLE roles (
                       id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                       name VARCHAR(50) NOT NULL UNIQUE,
                       description VARCHAR(255),
                       created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 2. USERS
CREATE TABLE users (
                       id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                       username VARCHAR(100) NOT NULL UNIQUE,
                       email VARCHAR(255) NOT NULL UNIQUE,
                       password_hash VARCHAR(255) NOT NULL,
                       full_name VARCHAR(150) NOT NULL,
                       is_active BOOLEAN NOT NULL DEFAULT TRUE,
                       created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
                       updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 3. USER ROLES
CREATE TABLE user_roles (
                            user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
                            role_id UUID NOT NULL REFERENCES roles(id),
                            PRIMARY KEY (user_id, role_id)
);

-- 4. CATEGORIES
CREATE TABLE categories (
                            id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                            name VARCHAR(100) NOT NULL UNIQUE,
                            description VARCHAR(255),
                            is_active BOOLEAN NOT NULL DEFAULT TRUE,
                            created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
                            updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 5. PRODUCTS
CREATE TABLE products (
                          id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                          sku VARCHAR(100) NOT NULL UNIQUE,
                          name VARCHAR(150) NOT NULL,
                          description TEXT,
                          category_id UUID REFERENCES categories(id),
                          unit_of_measure VARCHAR(30) NOT NULL,
                          unit_price NUMERIC(12,2) NOT NULL DEFAULT 0,
                          is_active BOOLEAN NOT NULL DEFAULT TRUE,
                          created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
                          updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

                          CONSTRAINT chk_product_price_non_negative
                              CHECK (unit_price >= 0)
);

-- 6. WAREHOUSES
CREATE TABLE warehouses (
                            id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                            code VARCHAR(50) NOT NULL UNIQUE,
                            name VARCHAR(150) NOT NULL,
                            address TEXT,
                            city VARCHAR(100),
                            state VARCHAR(100),
                            country VARCHAR(100),
                            postal_code VARCHAR(20),
                            is_active BOOLEAN NOT NULL DEFAULT TRUE,
                            created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
                            updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 7. STORAGE LOCATIONS
CREATE TABLE storage_locations (
                                   id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                                   warehouse_id UUID NOT NULL REFERENCES warehouses(id),
                                   code VARCHAR(50) NOT NULL,
                                   name VARCHAR(100),
                                   location_type VARCHAR(30) NOT NULL DEFAULT 'STANDARD',
                                   is_active BOOLEAN NOT NULL DEFAULT TRUE,
                                   created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                   updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

                                   CONSTRAINT uq_storage_location_code_per_warehouse
                                       UNIQUE (warehouse_id, code),

                                   CONSTRAINT chk_storage_location_type
                                       CHECK (
                                           location_type IN (
                                                             'STANDARD',
                                                             'RECEIVING',
                                                             'PICKING',
                                                             'SHIPPING',
                                                             'RETURNS'
                                               )
                                           )
);

-- =========================================================
-- INDEXES
-- =========================================================

CREATE INDEX idx_products_category_id
    ON products(category_id);

CREATE INDEX idx_storage_locations_warehouse_id
    ON storage_locations(warehouse_id);

CREATE INDEX idx_users_is_active
    ON users(is_active);

-- =========================================================
-- INITIAL ROLES
-- =========================================================

INSERT INTO roles (name, description) VALUES
                                          ('ADMIN', 'Full system access'),
                                          ('INVENTORY_MANAGER', 'Manage inventory and stock operations'),
                                          ('WAREHOUSE_OPERATOR', 'Perform warehouse operations'),
                                          ('ORDER_MANAGER', 'Manage customer orders and fulfillment');
