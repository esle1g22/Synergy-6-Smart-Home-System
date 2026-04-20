package app.database;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseManager {

    private static final String DB_URL = "jdbc:sqlite:data/app.db";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }

    public static void initialize() {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {

            InputStream input = DatabaseManager.class.getResourceAsStream("/db/schema.sql");
            if (input == null) {
                System.err.println("schema.sql not found in resources!");
                return;
            }

            BufferedReader reader = new BufferedReader(new InputStreamReader(input));
            StringBuilder sql = new StringBuilder();
            String line;

            while ((line = reader.readLine()) != null) {
                if (line.trim().startsWith("--")) {
                    continue;
                }
                sql.append(line);

                if (line.trim().endsWith(";")) {
                    try {
                        stmt.execute(sql.toString());
                    } catch (SQLException e) {
                        if (!e.getMessage().contains("duplicate column name")) {
                            System.err.println("Schema statement failed: " + e.getMessage());
                        }
                    }
                    sql.setLength(0);
                }
            }

            reader.close();
            System.out.println("Database initialized successfully.");

        } catch (Exception e) {
            System.err.println("Failed to initialize database: " + e.getMessage());
            e.printStackTrace();
        }
    }
}