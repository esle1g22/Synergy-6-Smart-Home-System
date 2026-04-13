package app.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class SolarProductionDatabase {

    public static boolean addRecord(int solarPanelId, double energyGenerated) {
        String sql = "INSERT INTO  solar_production (solar_panel_id, energy_generated) VALUES (?, ?)";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, solarPanelId);
            pstmt.setDouble(2, energyGenerated);
            pstmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.err.println("Add generation record failed: " + e.getMessage());
            return false;
        }
    }

    public static double getTotalByPanel(int solarPanelId) {
        String sql = "SELECT SUM(energy_generated) AS total FROM  solar_production WHERE solar_panel_id = ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, solarPanelId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getDouble("total");
            }

        } catch (SQLException e) {
            System.err.println("Get total generation failed: " + e.getMessage());
        }

        return 0.0;
    }
    public static double getCurrent(int solarPanelId) {
        String sql = "SELECT energy_generated FROM solar_production WHERE solar_panel_id = ? ORDER BY recorded_at DESC LIMIT 1";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, solarPanelId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) return rs.getDouble("energy_generated");
            }
        } catch (SQLException e) {
            System.err.println("Get current generation failed: " + e.getMessage());
        }
        return 0.0;
    }

    public static List<Map.Entry<String, Double>> getRecent(int solarPanelId, int count) {
        List<Map.Entry<String, Double>> list = new ArrayList<>();
        if (count <= 0) return list;
        String sql = "SELECT recorded_at, energy_generated FROM solar_production WHERE solar_panel_id = ? ORDER BY recorded_at DESC LIMIT ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, solarPanelId);
            pstmt.setInt(2, count);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    list.add(0, new AbstractMap.SimpleEntry<>(rs.getString("recorded_at"), rs.getDouble("energy_generated")));
                }
            }
        } catch (SQLException e) {
            System.err.println("Get recent generation failed: " + e.getMessage());
        }
        return list;
    }
}
