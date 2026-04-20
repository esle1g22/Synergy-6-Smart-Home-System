CREATE TABLE IF NOT EXISTS users (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    username TEXT NOT NULL UNIQUE,
    email TEXT NOT NULL UNIQUE,
    password TEXT NOT NULL,
    role TEXT NOT NULL DEFAULT 'user',
    city_id INTEGER,
    postal_code TEXT,
    is_timeofuse INTEGER NOT NULL DEFAULT 0,
    solar_implementation INTEGER NOT NULL DEFAULT 0,
    solar_size REAL NOT NULL DEFAULT 0.0,
    battery_implementation INTEGER NOT NULL DEFAULT 0,
    battery_size REAL NOT NULL DEFAULT 0.0,
    FOREIGN KEY (city_id) REFERENCES cities(id)
);

CREATE TABLE IF NOT EXISTS cities (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    name TEXT NOT NULL UNIQUE,
    location_id TEXT NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS appliance_group (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    name TEXT NOT NULL,
    user_id INTEGER NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS appliances (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    name TEXT NOT NULL,
    picture TEXT,
    mac_address TEXT UNIQUE,
    ip_address TEXT,
    group_id INTEGER,
    user_id INTEGER NOT NULL,
    status INTEGER NOT NULL DEFAULT 0,
    lock_mode INTEGER NOT NULL DEFAULT 0,
    power_consumption REAL NOT NULL DEFAULT 0.0,
    FOREIGN KEY (group_id) REFERENCES appliance_group(id),
    FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS appliances_timer (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    appliance_id INTEGER NOT NULL,
    enabled INTEGER NOT NULL DEFAULT 0,
    on_time TEXT,
    off_time TEXT,
    FOREIGN KEY (appliance_id) REFERENCES appliances(id)
);

CREATE TABLE IF NOT EXISTS energy_consumption (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    appliance_id INTEGER NOT NULL,
    consumption REAL NOT NULL,
    start_time DATETIME NOT NULL DEFAULT (datetime('now')),
    end_time DATETIME,
    FOREIGN KEY (appliance_id) REFERENCES appliances(id)
);

CREATE TABLE IF NOT EXISTS energy_consumption_hourly (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id INTEGER NOT NULL,
    appliance_id INTEGER,
    date DATE NOT NULL,
    hour INTEGER NOT NULL,
    energy_use REAL NOT NULL DEFAULT 0,
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (appliance_id) REFERENCES appliances(id)
);

CREATE TABLE IF NOT EXISTS energy_consumption_daily (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id INTEGER NOT NULL,
    date DATE NOT NULL,
    energy_use REAL NOT NULL DEFAULT 0,
    FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS energy_consumption_weekly (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id INTEGER NOT NULL,
    week_start DATE NOT NULL,
    energy_use REAL NOT NULL DEFAULT 0,
    FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS energy_consumption_monthly (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id INTEGER NOT NULL,
    year INTEGER NOT NULL,
    month INTEGER NOT NULL,
    energy_use REAL NOT NULL DEFAULT 0,
    FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS bill_hourly (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id INTEGER NOT NULL,
    date DATE NOT NULL,
    hour INTEGER NOT NULL,
    amount REAL NOT NULL DEFAULT 0,
    FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS bill_daily (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id INTEGER NOT NULL,
    date DATE NOT NULL,
    amount REAL NOT NULL DEFAULT 0,
    FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS bill_weekly (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id INTEGER NOT NULL,
    week_start DATE NOT NULL,
    amount REAL NOT NULL DEFAULT 0,
    FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS bill_monthly (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id INTEGER NOT NULL,
    year INTEGER NOT NULL,
    month INTEGER NOT NULL,
    amount REAL NOT NULL DEFAULT 0,
    FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS solar_panels (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id INTEGER NOT NULL,
    capacity REAL NOT NULL DEFAULT 0.0,
    efficiency INTEGER NOT NULL DEFAULT 0,
    enabled INTEGER NOT NULL DEFAULT 0,
    FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS batteries (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    solar_panel_id INTEGER NOT NULL,
    capacity REAL NOT NULL DEFAULT 0.0,
    battery_level REAL NOT NULL DEFAULT 0.0,
    FOREIGN KEY (solar_panel_id) REFERENCES solar_panels(id)
);

CREATE TABLE IF NOT EXISTS battery_history (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    battery_id INTEGER NOT NULL,
    battery_level REAL NOT NULL,
    recorded_at DATETIME NOT NULL DEFAULT (datetime('now')),
    FOREIGN KEY (battery_id) REFERENCES batteries(id)
);

CREATE TABLE IF NOT EXISTS solar_production (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    solar_panel_id INTEGER NOT NULL,
    energy_generated REAL NOT NULL,
    recorded_at DATETIME NOT NULL DEFAULT (datetime('now')),
    FOREIGN KEY (solar_panel_id) REFERENCES solar_panels(id)
);

CREATE TABLE IF NOT EXISTS suggestions (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id INTEGER NOT NULL,
    message TEXT NOT NULL,
    potential_saving REAL DEFAULT 0.0,
    is_viewed INTEGER NOT NULL DEFAULT 0,
    created_at DATETIME NOT NULL DEFAULT (datetime('now')),
    FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS feedback (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id INTEGER NOT NULL,
    message TEXT NOT NULL,
    created_at DATETIME NOT NULL DEFAULT (datetime('now')),
    FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS electricity_price (
    id INTEGER PRIMARY KEY CHECK (id = 1),
    general_1 REAL NOT NULL DEFAULT 0.218,
    general_2 REAL NOT NULL DEFAULT 0.218,
    general_3 REAL NOT NULL DEFAULT 0.334,
    general_4 REAL NOT NULL DEFAULT 0.516,
    general_5 REAL NOT NULL DEFAULT 0.516,
    general_6 REAL NOT NULL DEFAULT 0.546,
    general_7 REAL NOT NULL DEFAULT 0.546,
    general_8 REAL NOT NULL DEFAULT 0.571,
    general_9 REAL NOT NULL DEFAULT 0.571,
    general_10 REAL NOT NULL DEFAULT 0.571,
    peak_hour_start INTEGER NOT NULL DEFAULT 14,
    peak_hour_end INTEGER NOT NULL DEFAULT 22,
    off_peak_rate REAL NOT NULL DEFAULT 0.2443,
    peak_rate REAL NOT NULL DEFAULT 0.2852
);

INSERT OR IGNORE INTO electricity_price (id) VALUES (1);