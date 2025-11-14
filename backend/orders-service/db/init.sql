-- Schema initialization for orders-service
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

CREATE TABLE IF NOT EXISTS orders (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    customer_name VARCHAR(100) NOT NULL,
    status VARCHAR(50) NOT NULL,
    total_amount DECIMAL(12, 2) NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW(),
    completed_at TIMESTAMP,
    cancellation_reason VARCHAR(500)
);

CREATE TABLE IF NOT EXISTS order_item (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    order_id UUID NOT NULL,
    product_id UUID NOT NULL,
    product_name VARCHAR(100) NOT NULL,
    price DECIMAL(10, 2) NOT NULL,
    quantity INT NOT NULL,
    CONSTRAINT fk_order_item_order
        FOREIGN KEY (order_id) REFERENCES orders (id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS product_local (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    name VARCHAR(100) NOT NULL,
    price DECIMAL(10, 2) NOT NULL,
    stock INT NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    updated_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE OR REPLACE FUNCTION set_orders_updated_at()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = NOW();
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

DROP TRIGGER IF EXISTS orders_set_updated_at ON orders;
CREATE TRIGGER orders_set_updated_at
BEFORE UPDATE ON orders
FOR EACH ROW
EXECUTE FUNCTION set_orders_updated_at();

INSERT INTO product_local (id, name, price, stock, active, updated_at) VALUES
    ('11111111-1111-1111-1111-111111111111', 'Laptop Lenovo ThinkPad', 950.00, 25, TRUE, NOW()),
    ('22222222-2222-2222-2222-222222222222', 'Monitor Dell 24"', 220.00, 40, TRUE, NOW()),
    ('33333333-3333-3333-3333-333333333333', 'Teclado Mecánico Logitech', 120.00, 60, TRUE, NOW()),
    ('44444444-4444-4444-4444-444444444444', 'Mouse Inalámbrico MX Master', 99.90, 35, TRUE, NOW()),
    ('55555555-5555-5555-5555-555555555555', 'Docking Station USB-C', 180.00, 18, TRUE, NOW())
ON CONFLICT (id) DO NOTHING;
