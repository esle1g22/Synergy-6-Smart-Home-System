package app.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class BatteryDatabase {

    public static boolean addBattery(int solarPanelId, double capacity) {
        String sql = "INSERT INTO batteries (solar_panel_id, capacity, battery_level) VALUES (?, ?, 0.0)";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, solarPanelId);
            pstmt.setDouble(2, capacity);
            pstmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.err.println("Add battery failed: " + e.getMessage());
            return false;
        }
    }

    public static double getBatteryLevel(int batteryId) {
        String sql = "SELECT battery_level FROM batteries WHERE id = ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, batteryId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getDouble("battery_level");
            }

        } catch (SQLException e) {
            System.err.println("Get battery level failed: " + e.getMessage());
        }

        return 0.0;
    }

    public static boolean updateBatteryLevel(int batteryId, double newLevel) {
        String sql = "UPDATE batteries SET battery_level = ? WHERE id = ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setDouble(1, newLevel);
            pstmt.setInt(2, batteryId);
            pstmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.err.println("Update battery level failed: " + e.getMessage());
            return false;
        }
    }

    public static double getCapacity(int batteryId) {
        String sql = "SELECT capacity FROM batteries WHERE id = ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, batteryId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getDouble("capacity");
            }

        } catch (SQLException e) {
            System.err.println("Get battery capacity failed: " + e.getMessage());
        }

        return 0.0;
    }
}
