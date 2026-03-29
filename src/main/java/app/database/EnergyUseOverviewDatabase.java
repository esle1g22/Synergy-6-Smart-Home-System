package app.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class EnergyUseOverviewDatabase {

    public static boolean addOverview(int userId, String startDate, String endDate, double solarCost) {
        String sql = "INSERT INTO energy_use_overview (user_id, start_date, end_date, solar_cost) VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            pstmt.setString(2, startDate);
            pstmt.setString(3, endDate);
            pstmt.setDouble(4, solarCost);
            pstmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.err.println("Add overview failed: " + e.getMessage());
            return false;
        }
    }

    public static double getWeeklyCost(int userId) {
        String sql = "SELECT solar_cost FROM energy_use_overview WHERE user_id = ? ORDER BY end_date DESC LIMIT 1";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getDouble("solar_cost");
            }

        } catch (SQLException e) {
            System.err.println("Get weekly cost failed: " + e.getMessage());
        }

        return 0.0;
    }

    public static double getMonthlyCost(int userId) {
        String sql = "SELECT SUM(solar_cost) AS total FROM energy_use_overview WHERE user_id = ? AND start_date >= date('now', '-30 days')";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getDouble("total");
            }

        } catch (SQLException e) {
            System.err.println("Get monthly cost failed: " + e.getMessage());
        }

        return 0.0;
    }
}
