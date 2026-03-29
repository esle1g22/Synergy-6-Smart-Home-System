package app.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class BillImpactDatabase {

    public static boolean addImpact(int userId, double currentBill, double projectedBill, double savings) {
        String sql = "INSERT INTO bill_impact (user_id, current_bill, projected_bill, savings) VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            pstmt.setDouble(2, currentBill);
            pstmt.setDouble(3, projectedBill);
            pstmt.setDouble(4, savings);
            pstmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.err.println("Add bill impact failed: " + e.getMessage());
            return false;
        }
    }

    public static double calculateImpact(int userId) {
        String sql = "SELECT current_bill, projected_bill FROM bill_impact WHERE user_id = ? ORDER BY id DESC LIMIT 1";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getDouble("current_bill") - rs.getDouble("projected_bill");
            }

        } catch (SQLException e) {
            System.err.println("Calculate impact failed: " + e.getMessage());
        }

        return 0.0;
    }

    public static double getSavings(int userId) {
        String sql = "SELECT savings FROM bill_impact WHERE user_id = ? ORDER BY id DESC LIMIT 1";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getDouble("savings");
            }

        } catch (SQLException e) {
            System.err.println("Get savings failed: " + e.getMessage());
        }

        return 0.0;
    }
}
