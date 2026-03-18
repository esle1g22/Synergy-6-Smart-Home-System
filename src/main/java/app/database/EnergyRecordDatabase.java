package app.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class EnergyRecordDatabase {

    public static boolean addRecord(int userId, double energyConsumed, double cost) {
        String sql = "INSERT INTO energy_record (user_id, energy_consumed, cost) VALUES (?, ?, ?)";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            pstmt.setDouble(2, energyConsumed);
            pstmt.setDouble(3, cost);
            pstmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.err.println("Add energy record failed: " + e.getMessage());
            return false;
        }
    }

    public static double getEnergy(int userId, String date) {
        String sql = "SELECT energy_consumed FROM energy_record WHERE user_id = ? AND recorded_date = ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            pstmt.setString(2, date);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getDouble("energy_consumed");
            }

        } catch (SQLException e) {
            System.err.println("Get energy record failed: " + e.getMessage());
        }

        return 0.0;
    }

    public static double getTotalCost(int userId) {
        String sql = "SELECT SUM(cost) AS total FROM energy_record WHERE user_id = ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getDouble("total");
            }

        } catch (SQLException e) {
            System.err.println("Get total cost failed: " + e.getMessage());
        }

        return 0.0;
    }
}
