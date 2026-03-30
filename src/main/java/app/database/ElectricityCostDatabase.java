package app.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ElectricityCostDatabase {

    public static boolean addCost(int userId, String period, double amount, double rate) {
        String sql = "INSERT INTO electricity_cost (user_id, period, amount, rate) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            pstmt.setString(2, period);
            pstmt.setDouble(3, amount);
            pstmt.setDouble(4, rate);
            pstmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.err.println("Add electricity cost failed: " + e.getMessage());
            return false;
        }
    }

    public static double calculateCost(int userId, String period) {
        String sql = "SELECT amount, rate FROM electricity_cost WHERE user_id = ? AND period = ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            pstmt.setString(2, period);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getDouble("amount") * rs.getDouble("rate");
            }

        } catch (SQLException e) {
            System.err.println("Calculate cost failed: " + e.getMessage());
        }
        return 0.0;
    }

    public static double getCostByWeek(int userId) {
        String sql = "SELECT SUM(amount * rate) AS total FROM electricity_cost WHERE user_id = ? AND period = 'weekly'";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getDouble("total");
            }

        } catch (SQLException e) {
            System.err.println("Get weekly cost failed: " + e.getMessage());
        }
        return 0.0;
    }

    public static double getCostByMonth(int userId, String yearMonth) {
        String sql = "SELECT SUM(amount * rate) AS total FROM electricity_cost WHERE user_id = ? AND period = ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            pstmt.setString(2, yearMonth);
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
