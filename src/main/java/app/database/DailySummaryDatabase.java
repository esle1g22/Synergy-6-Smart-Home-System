package app.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DailySummaryDatabase {

    public static class DailySummaryEntry {
        public final int id;
        public final double energy;
        public final String description;

        public DailySummaryEntry(int id, double energy, String description) {
            this.id = id;
            this.energy = energy;
            this.description = description;
        }
    }

    // Add a new summary
    public static boolean addSummary(int userId, double totalEnergyConsumed, String description, String recordedDate) {
        String sql = "INSERT INTO daily_summary (user_id, total_energy_consumed, recorded_date, description) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            pstmt.setDouble(2, totalEnergyConsumed);
            pstmt.setString(3, recordedDate);
            pstmt.setString(4, description);
            pstmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.err.println("Add daily summary failed: " + e.getMessage());
            return false;
        }
    }

    // Get daily entries for a user on a specific date
    public static List<DailySummaryEntry> getDailySummaryByDate(int userId, String date) {
        List<DailySummaryEntry> list = new ArrayList<>();
        String sql = "SELECT id, total_energy_consumed, description " +
                "FROM daily_summary " +
                "WHERE user_id = ? AND recorded_date = ? " +
                "ORDER BY id ASC";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            pstmt.setString(2, date);

            System.out.println("Executing SQL: " + sql + " | userId=" + userId + " | date=" + date);

            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                int id = rs.getInt("id");
                double energy = rs.getDouble("total_energy_consumed");
                String description = rs.getString("description");
                System.out.println("Fetched: " + id + ", " + energy + ", " + description);
                list.add(new DailySummaryEntry(id, energy, description));
            }

        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("Fetching daily summary for userId=" + userId + " date=" + date);
        }

        return list;
    }

    // Get total energy for a user on a specific date
    public static double getTotalByDate(int userId, String date) {
        String sql = "SELECT SUM(total_energy_consumed) AS total FROM daily_summary WHERE user_id = ? AND recorded_date = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            pstmt.setString(2, date);

            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) return rs.getDouble("total");

        } catch (SQLException e) {
            System.err.println("Get daily total failed: " + e.getMessage());
        }
        return 0.0;
    }
}