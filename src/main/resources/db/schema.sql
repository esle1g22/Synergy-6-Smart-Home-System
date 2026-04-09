CREATE TABLE IF NOT EXISTS users (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    username TEXT NOT NULL UNIQUE,
    email TEXT NOT NULL UNIQUE,
    password TEXT NOT NULL,
    role TEXT NOT NULL DEFAULT 'user'
);

CREATE TABLE IF NOT EXISTS groups (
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
    FOREIGN KEY (group_id) REFERENCES groups(id),
    FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS timer_schedules (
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
    recorded_at DATETIME NOT NULL DEFAULT (datetime('now')),
    end_time DATETIME,
    FOREIGN KEY (appliance_id) REFERENCES appliances(id)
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

CREATE TABLE IF NOT EXISTS energy_generation (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    solar_panel_id INTEGER NOT NULL,
    energy_generated REAL NOT NULL,
    recorded_at TEXT NOT NULL DEFAULT (datetime('now')),
    FOREIGN KEY (solar_panel_id) REFERENCES solar_panels(id)
);

CREATE TABLE IF NOT EXISTS suggestions (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id INTEGER NOT NULL,
    message TEXT NOT NULL,
    potential_saving REAL DEFAULT 0.0,
    is_viewed INTEGER NOT NULL DEFAULT 0,
    created_at TEXT NOT NULL DEFAULT (datetime('now')),
    FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS notifications (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id INTEGER NOT NULL,
    message TEXT NOT NULL,
    created_at TEXT NOT NULL DEFAULT (datetime('now')),
    FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS daily_summary (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id INTEGER NOT NULL,
    total_energy_consumed REAL NOT NULL DEFAULT 0.0,
    recorded_date TEXT NOT NULL DEFAULT (date('now')),
    FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS energy_use_overview (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id INTEGER NOT NULL,
    start_date TEXT NOT NULL,
    end_date TEXT NOT NULL,
    solar_cost REAL NOT NULL DEFAULT 0.0,
    FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS electricity_cost (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id INTEGER NOT NULL,
    period TEXT NOT NULL,
    amount REAL NOT NULL DEFAULT 0.0,
    rate REAL NOT NULL DEFAULT 0.0,
    FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS energy_record (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id INTEGER NOT NULL,
    recorded_date TEXT NOT NULL DEFAULT (date('now')),
    energy_consumed REAL NOT NULL DEFAULT 0.0,
    cost REAL NOT NULL DEFAULT 0.0,
    FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS bill_impact (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id INTEGER NOT NULL,
    current_bill REAL NOT NULL DEFAULT 0.0,
    projected_bill REAL NOT NULL DEFAULT 0.0,
    savings REAL NOT NULL DEFAULT 0.0,
    FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS top_appliance_list (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id INTEGER NOT NULL,
    recorded_date TEXT NOT NULL DEFAULT (date('now')),
    appliance_id INTEGER NOT NULL,
    consumption REAL NOT NULL DEFAULT 0.0,
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (appliance_id) REFERENCES appliances(id)
);
