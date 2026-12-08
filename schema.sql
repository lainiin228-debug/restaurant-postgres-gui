CREATE DATABASE restaurant_db;


CREATE TABLE IF NOT EXISTS dishes (
    dish_id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    category VARCHAR(60) NOT NULL,
    price NUMERIC(10, 2) NOT NULL CHECK (price > 0),
    available BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS cafe_tables (
    table_id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    table_number INTEGER NOT NULL UNIQUE CHECK (table_number > 0),
    seats SMALLINT NOT NULL CHECK (seats > 0),
    status VARCHAR(20) NOT NULL DEFAULT 'FREE' CHECK (status IN ('FREE', 'OCCUPIED', 'RESERVED'))
);

CREATE TABLE IF NOT EXISTS orders (
    order_id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    table_id BIGINT REFERENCES cafe_tables(table_id) ON DELETE SET NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    status VARCHAR(20) NOT NULL DEFAULT 'NEW' CHECK (status IN ('NEW', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED'))
);

CREATE TABLE IF NOT EXISTS order_items (
    order_item_id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    order_id BIGINT NOT NULL REFERENCES orders(order_id) ON DELETE CASCADE,
    dish_id BIGINT NOT NULL REFERENCES dishes(dish_id) ON DELETE RESTRICT,
    quantity INTEGER NOT NULL CHECK (quantity > 0),
    unit_price NUMERIC(10, 2) NOT NULL CHECK (unit_price > 0),
    UNIQUE (order_id, dish_id)
);

INSERT INTO dishes(name, category, price, available) VALUES
    ('Борщ', 'Супы', 850.00, TRUE),
    ('Цезарь с курицей', 'Салаты', 1250.00, TRUE),
    ('Чизкейк', 'Десерты', 700.00, TRUE)
ON CONFLICT DO NOTHING;

INSERT INTO cafe_tables(table_number, seats) VALUES (1, 2), (2, 4), (3, 6)
ON CONFLICT (table_number) DO NOTHING;
