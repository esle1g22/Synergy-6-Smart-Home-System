package app.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class SolarPanelDatabase {

    public static boolean addPanel(int userId, double capacity, int efficiency) {
        String sql = "INSERT INTO solar_panels (user_id, capacity, efficiency, enabled) VALUES (?, ?, ?, 1)";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            pstmt.setDouble(2, capacity);
            pstmt.setInt(3, efficiency);
            pstmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.err.println("Add solar panel failed: " + e.getMessage());
            return false;
        }
    }

    public static boolean togglePanel(int panelId) {
        String sql = "UPDATE solar_panels SET enabled = CASE WHEN enabled = 0 THEN 1 ELSE 0 END WHERE id = ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, panelId);
            pstmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.err.println("Toggle solar panel failed: " + e.getMessage());
            return false;
        }
    }

    public static double getCapacity(int panelId) {
        String sql = "SELECT capacity FROM solar_panels WHERE id = ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, panelId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getDouble("capacity");
            }

        } catch (SQLException e) {
            System.err.println("Get capacity failed: " + e.getMessage());
        }

        return 0.0;
    }

    public static boolean isEnabled(int panelId) {
        String sql = "SELECT enabled FROM solar_panels WHERE id = ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, panelId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt("enabled") == 1;
            }

        } catch (SQLException e) {
            System.err.println("Check panel enabled failed: " + e.getMessage());
        }

        return false;
    }
    public static int getEfficiency(int panelId) {
        String sql = "SELECT efficiency FROM solar_panels WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, panelId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) return rs.getInt("efficiency");
            }
        } catch (SQLException e) {
            System.err.println("Get efficiency failed: " + e.getMessage());
        }
        return 0;
    }
}
