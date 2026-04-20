package app.database;

import java.sql.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class TableQuery {

    // Get all table names in the database
    public static List<String> getTableNames() throws SQLException {
        List<String> names = new ArrayList<>();
        Connection conn = DatabaseManager.getConnection();
        DatabaseMetaData meta = conn.getMetaData();

        try (ResultSet rs = meta.getTables(null, null, "%", new String[]{"TABLE"})) {
            while (rs.next()) {
                names.add(rs.getString("TABLE_NAME"));
            }
        }
        return names;
    }

    // Get all columns and rows for a given table
    public static TableResult queryTable(String tableName) throws SQLException {
        List<String> columns = new ArrayList<>();
        List<Map<String, Object>> rows = new ArrayList<>();

        String sql = "SELECT * FROM " + tableName;  // safe if tableName comes from getTableNames()

        try (Statement stmt = DatabaseManager.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            ResultSetMetaData meta = rs.getMetaData();
            int colCount = meta.getColumnCount();

            for (int i = 1; i <= colCount; i++) {
                columns.add(meta.getColumnName(i));
            }

            while (rs.next()) {
                Map<String, Object> row = new LinkedHashMap<>();
                for (String col : columns) {
                    row.put(col, rs.getObject(col));
                }
                rows.add(row);
            }
        }

        return new TableResult(columns, rows);
    }

    public static Map<String, String> getColumnTypes(String tableName) {
        try {
            Map<String, String> columnTypes = new LinkedHashMap<>();
            Connection conn = DatabaseManager.getConnection();
            DatabaseMetaData meta = conn.getMetaData();
            ResultSet rs = meta.getColumns(null, null, tableName, null);
            while (rs.next()) {
                String columnName = rs.getString("COLUMN_NAME");
                String typeName   = rs.getString("TYPE_NAME");
                columnTypes.put(columnName, typeName);
            }
            return columnTypes;

        } catch (SQLException e) {
            System.err.println("Error while getting column types: " + e.getMessage());
            return null;
        }
    }

    public static boolean insertRow(String tableName, Map<String, String> columnValues) {
        String columns      = String.join(", ", columnValues.keySet());
        String placeholders = columnValues.keySet().stream()
                .map(k -> "?")
                .collect(Collectors.joining(", "));

        String sql = "INSERT INTO " + tableName + " (" + columns + ") VALUES (" + placeholders + ")";

        try (PreparedStatement stmt = DatabaseManager.getConnection().prepareStatement(sql)) {
            int i = 1;
            for (String val : columnValues.values()) {
                stmt.setString(i++, val);
            }
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("insertRow failed: " + e.getMessage());
            return false;
        }
    }

    public static void deleteRow(String tableName, String primaryKeyColumn, int id) throws SQLException {
        String sql = "DELETE FROM " + tableName + " WHERE " + primaryKeyColumn + " = ?";
        Connection conn = DatabaseManager.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        }
    }

    public static boolean updateCell(String tableName, String column, String newValue, String primaryKeyColumn, int id) throws SQLException {
        String sql = "UPDATE " + tableName + " SET " + column + " = ? WHERE " + primaryKeyColumn + " = ?";
        Connection conn = DatabaseManager.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, newValue);
            stmt.setInt(2, id);
            return stmt.executeUpdate() > 0; // true = at least 1 row affected
        }
    }

    public record TableResult(List<String> columns, List<Map<String, Object>> rows) {}
}
