package app.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class EnergyGenerationDatabase {

    public static boolean addRecord(int solarPanelId, double energyGenerated) {
        String sql = "INSERT INTO energy_generation (solar_panel_id, energy_generated) VALUES (?, ?)";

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
        String sql = "SELECT SUM(energy_generated) AS total FROM energy_generation WHERE solar_panel_id = ?";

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
}
