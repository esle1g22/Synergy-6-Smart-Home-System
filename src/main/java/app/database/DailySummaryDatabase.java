package app.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DailySummaryDatabase {

    public static boolean addSummary(int userId, double totalEnergyConsumed) {
        String sql = "INSERT INTO daily_summary (user_id, total_energy_consumed) VALUES (?, ?)";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            pstmt.setDouble(2, totalEnergyConsumed);
            pstmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.err.println("Add daily summary failed: " + e.getMessage());
            return false;
        }
    }

    public static double getTotalByDate(int userId, String date) {
        String sql = "SELECT total_energy_consumed FROM daily_summary WHERE user_id = ? AND recorded_date = ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            pstmt.setString(2, date);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getDouble("total_energy_consumed");
            }

        } catch (SQLException e) {
            System.err.println("Get daily summary failed: " + e.getMessage());
        }

        return 0.0;
    }

    public static double getTotalByUser(int userId) {
        String sql = "SELECT SUM(total_energy_consumed) AS total FROM daily_summary WHERE user_id = ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getDouble("total");
            }

        } catch (SQLException e) {
            System.err.println("Get total summary failed: " + e.getMessage());
        }

        return 0.0;
    }
}
