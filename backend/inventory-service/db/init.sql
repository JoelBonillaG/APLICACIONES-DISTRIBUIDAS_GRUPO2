-- Schema initialization for inventory-service
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

CREATE TABLE IF NOT EXISTS product (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    name VARCHAR(100) NOT NULL,
    description TEXT,
    price DECIMAL(10, 2) NOT NULL,
    stock INT NOT NULL,
    critical_level INT NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE OR REPLACE FUNCTION set_updated_at()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = NOW();
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

DROP TRIGGER IF EXISTS product_set_updated_at ON product;
CREATE TRIGGER product_set_updated_at
BEFORE UPDATE ON product
FOR EACH ROW
EXECUTE FUNCTION set_updated_at();

INSERT INTO product (id, name, description, price, stock, critical_level, active, created_at, updated_at) VALUES
    ('11111111-1111-1111-1111-111111111111', 'Laptop Lenovo ThinkPad', 'Equipo portátil para trabajo diario', 950.00, 25, 5, TRUE, NOW(), NOW()),
    ('22222222-2222-2222-2222-222222222222', 'Monitor Dell 24"', 'Monitor IPS Full HD de 24 pulgadas', 220.00, 40, 10, TRUE, NOW(), NOW()),
    ('33333333-3333-3333-3333-333333333333', 'Teclado Mecánico Logitech', 'Teclado mecánico con switches silenciosos', 120.00, 60, 15, TRUE, NOW(), NOW()),
    ('44444444-4444-4444-4444-444444444444', 'Mouse Inalámbrico MX Master', 'Mouse ergonómico con conectividad múltiple', 99.90, 35, 8, TRUE, NOW(), NOW()),
    ('55555555-5555-5555-5555-555555555555', 'Docking Station USB-C', 'Docking con múltiples puertos para laptops', 180.00, 18, 4, TRUE, NOW(), NOW())
ON CONFLICT (id) DO NOTHING;

