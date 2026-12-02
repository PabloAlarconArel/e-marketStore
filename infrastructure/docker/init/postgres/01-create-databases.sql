CREATE DATABASE marketstore_inventory;

CREATE USER orders_user WITH PASSWORD 'order_pass';
CREATE USER inventory_user WITH PASSWORD 'inventory_pass';

GRANT CONNECT ON DATABASE marketstore_orders TO orders_user;
GRANT CONNECT ON DATABASE marketstore_inventory TO inventory_user;

GRANT USAGE, CREATE ON SCHEMA public TO orders_user;
GRANT USAGE, CREATE ON SCHEMA public TO inventory_user;

\connect marketstore_orders

GRANT ALL PRIVILEGES ON SCHEMA public TO orders_user;
ALTER DEFAULT PRIVILEGES IN SCHEMA public
GRANT ALL PRIVILEGES ON TABLES TO orders_user;
ALTER DEFAULT PRIVILEGES IN SCHEMA public
GRANT ALL PRIVILEGES ON SEQUENCES TO orders_user;

\connect marketstore_inventory

GRANT ALL PRIVILEGES ON SCHEMA public TO inventory_user;
ALTER DEFAULT PRIVILEGES IN SCHEMA public
GRANT ALL PRIVILEGES ON TABLES TO inventory_user;
ALTER DEFAULT PRIVILEGES IN SCHEMA public
GRANT ALL PRIVILEGES ON SEQUENCES TO inventory_user;





