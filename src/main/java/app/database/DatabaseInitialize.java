package app.database;

import java.sql.Connection;
import java.sql.Statement;

public class DatabaseInitialize {

    public static void initialize() {
        String createUserTable = """
            CREATE TABLE IF NOT EXISTS users (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                username TEXT NOT NULL UNIQUE,
                password TEXT NOT NULL,
                role TEXT NOT NULL
            );
        """;

        String createDeviceTable = """
            CREATE TABLE IF NOT EXISTS devices (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL,
                type TEXT NOT NULL,
                status TEXT NOT NULL
            );
        """;

        try (Connection conn = Database.getConnection();
             Statement stmt = conn.createStatement()) {

            stmt.execute(createUserTable);
            stmt.execute(createDeviceTable);

            System.out.println("Database initialized successfully");

        } catch (Exception e) {
            System.err.println("Database initialization failed");
            e.printStackTrace();
        }
    }
}