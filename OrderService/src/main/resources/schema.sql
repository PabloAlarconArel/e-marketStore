CREATE TABLE IF NOT EXISTS orders (
    id BIGSERIAL PRIMARY KEY,
    created_at TIMESTAMP,
    last_modified_at TIMESTAMP,
    order_number VARCHAR(255) NOT NULL UNIQUE,
    customer_id VARCHAR(255) NOT NULL,
    status VARCHAR(30) NOT NULL,
    total_amount NUMERIC(19, 2) NOT NULL
    );

CREATE TABLE IF NOT EXISTS order_items (
    id BIGSERIAL PRIMARY KEY,
    order_id BIGINT NOT NULL REFERENCES orders(id),
    created_at TIMESTAMP,
    last_modified_at TIMESTAMP,
    product_id VARCHAR(255),
    sku_code VARCHAR(255) NOT NULL,
    product_name VARCHAR(255),
    quantity NUMERIC(19, 2) NOT NULL,
    unit_price NUMERIC(19, 2) NOT NULL,
    subtotal NUMERIC(19, 2) NOT NULL
    );

ALTER TABLE orders
    ADD COLUMN IF NOT EXISTS inventory_rejection_reason TEXT;

CREATE TABLE IF NOT EXISTS outbox_events (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    event_type VARCHAR(100) NOT NULL,
    payload TEXT NOT NULL,
    created_at TIMESTAMP NOT NULL,
    published_at TIMESTAMP
    );

ALTER TABLE outbox_events
    ALTER COLUMN id SET DEFAULT gen_random_uuid();
