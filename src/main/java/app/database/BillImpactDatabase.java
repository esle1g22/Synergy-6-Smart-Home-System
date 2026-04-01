package app.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

public class BillImpactDatabase {

    // Add a new record
    public static boolean addImpact(int userId, double currentBill, double projectedBill, double savings, LocalDate recordedDate) {
        String sql = "INSERT INTO bill_impact (user_id, current_bill, projected_bill, savings, recorded_date) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            pstmt.setDouble(2, currentBill);
            pstmt.setDouble(3, projectedBill);
            pstmt.setDouble(4, savings);
            pstmt.setString(5, recordedDate.toString());
            pstmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.err.println("Add bill impact failed: " + e.getMessage());
            return false;
        }
    }

    // Get total bill impact between two dates
    public static double getBillBetween(int userId, LocalDate start, LocalDate end) {
        String sql = "SELECT SUM(current_bill) AS total_current, SUM(projected_bill) AS total_projected FROM bill_impact " +
                "WHERE user_id = ? AND recorded_date BETWEEN ? AND ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            pstmt.setString(2, start.toString());
            pstmt.setString(3, end.toString());
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getDouble("total_current") - rs.getDouble("total_projected");
            }

        } catch (SQLException e) {
            System.err.println("Get bill between dates failed: " + e.getMessage());
        }

        return 0.0;
    }

    public static double getBillByHour(int userId, LocalDate date, int hour) {
        String sql = "SELECT SUM(current_bill - projected_bill) AS total " +
                "FROM bill_impact " +
                "WHERE user_id = ? AND recorded_date = ? AND hour = ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            pstmt.setString(2, date.toString());
            pstmt.setInt(3, hour);

            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) return rs.getDouble("total");

        } catch (SQLException e) {
            System.err.println("Get bill by hour failed: " + e.getMessage());
        }
        return 0.0;
    }

    // Get latest bill impact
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

    // Get latest savings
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


    public static double getBillByDate(int userId, LocalDate date) {
        String sql = "SELECT current_bill, projected_bill FROM bill_impact WHERE user_id = ? AND recorded_date = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            pstmt.setString(2, date.toString());
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) return rs.getDouble("current_bill") - rs.getDouble("projected_bill");
        } catch (SQLException e) {
            System.err.println("Get bill by date failed: " + e.getMessage());
        }
        return 0.0;
    }
}