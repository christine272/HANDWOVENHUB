-- ============================================================
--  HANDWOVEN HUB DATABASE
--  For SQLiteStudio — paste and execute this script
-- ============================================================

-- ─────────────────────────────────────────────
--  TABLES
-- ─────────────────────────────────────────────

CREATE TABLE IF NOT EXISTS users (
    id        INTEGER PRIMARY KEY AUTOINCREMENT,
    username  TEXT UNIQUE NOT NULL,
    password  TEXT NOT NULL,
    full_name TEXT,
    email     TEXT,
    phone     TEXT,
    address   TEXT,
    role      TEXT NOT NULL DEFAULT 'customer'
);

CREATE TABLE IF NOT EXISTS products (
    id          INTEGER PRIMARY KEY AUTOINCREMENT,
    name        TEXT NOT NULL,
    description TEXT,
    price       REAL NOT NULL,
    stock       INTEGER DEFAULT 0,
    category    TEXT,
    image_path  TEXT
);

CREATE TABLE IF NOT EXISTS orders (
    id           INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id      INTEGER NOT NULL,
    order_date   TEXT NOT NULL,
    total_amount REAL NOT NULL,
    status       TEXT DEFAULT 'Pending',
    FOREIGN KEY(user_id) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS order_items (
    id         INTEGER PRIMARY KEY AUTOINCREMENT,
    order_id   INTEGER NOT NULL,
    product_id INTEGER NOT NULL,
    quantity   INTEGER NOT NULL,
    unit_price REAL NOT NULL,
    FOREIGN KEY(order_id)   REFERENCES orders(id),
    FOREIGN KEY(product_id) REFERENCES products(id)
);

CREATE TABLE IF NOT EXISTS cart (
    id         INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id    INTEGER NOT NULL,
    product_id INTEGER NOT NULL,
    quantity   INTEGER NOT NULL DEFAULT 1,
    FOREIGN KEY(user_id)    REFERENCES users(id),
    FOREIGN KEY(product_id) REFERENCES products(id)
);

-- ─────────────────────────────────────────────
--  ACCOUNTS
-- ─────────────────────────────────────────────

-- Admin account
INSERT OR IGNORE INTO users (username, password, full_name, email, phone, address, role)
VALUES (
    'admin',
    'admin123',
    'Administrator',
    'handwovenhub@gmail.com',
    '0935-315-2547',
    'Poblacion Ward II, Minglanilla Cebu',
    'admin'
);

-- Customer account
INSERT OR IGNORE INTO users (username, password, full_name, email, phone, address, role)
VALUES (
    'customer1',
    'customer123',
    'Juan Dela Cruz',
    'juan@gmail.com',
    '0912-345-6789',
    'Cebu City, Cebu',
    'customer'
);

-- ─────────────────────────────────────────────
--  SAMPLE PRODUCTS
-- ─────────────────────────────────────────────

INSERT OR IGNORE INTO products (name, description, price, stock, category, image_path) VALUES
('Handwoven Table Runner',    'Beautiful handwoven table runner by local artisans.',    345.00, 10, 'Table Runners', '/images/SHOP1.jpg'),
('Artisan Woven Tote Bag',    'Handcrafted woven tote bag.',                            449.00,  8, 'Bags',          '/images/SHOP2.jpg'),
('Handcrafted Throw Pillows', 'Soft and beautifully woven throw pillows.',              237.00, 15, 'Pillows',       '/images/SHOP3.jpg'),
('Rustic Woven Wall Hanging', 'Rustic handwoven wall hanging.',                         219.00, 12, 'Wall Hanging',  '/images/SHOP4.jpg'),
('Boho Fringe Scarf',         'Boho-style fringe scarf handwoven by local artisans.',  129.00, 20, 'Scarves',       '/images/boho.png'),
('Indigo Shibori Scarf',      'Indigo shibori-dyed scarf with intricate patterns.',    146.00, 18, 'Scarves',       '/images/indigo.png'),
('Autumn Harvest Scarf',      'Warm autumn tones woven into a cozy stylish scarf.',    158.00, 14, 'Scarves',       '/images/autumn.png');

-- ─────────────────────────────────────────────
--  VERIFY ACCOUNTS
-- ─────────────────────────────────────────────

SELECT id, username, full_name, email, role FROM users;
