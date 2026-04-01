package app.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

public class EnergyUseOverviewDatabase {

    // Add overview with both solar_cost and energy_use
    public static boolean addOverview(int userId, String startDate, String endDate, double solarCost, double energyUse, Integer hour) {
        String sql = "INSERT INTO energy_use_overview (user_id, start_date, end_date, solar_cost, energy_use, hour) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            pstmt.setString(2, startDate);
            pstmt.setString(3, endDate);
            pstmt.setDouble(4, solarCost);
            pstmt.setDouble(5, energyUse);

            if (hour != null) pstmt.setInt(6, hour);
            else pstmt.setNull(6, java.sql.Types.INTEGER);

            pstmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.err.println("Add overview failed: " + e.getMessage());
            return false;
        }
    }

    // Get total solar_cost between dates
    public static double getSolarCostBetween(int userId, LocalDate start, LocalDate end) {
        String sql = """
            SELECT SUM(solar_cost) AS total
            FROM energy_use_overview
            WHERE user_id = ?
            AND start_date >= ?
            AND end_date <= ?
        """;

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            pstmt.setString(2, start.toString());
            pstmt.setString(3, end.toString());

            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) return rs.getDouble("total");

        } catch (SQLException e) {
            System.err.println("Get solar cost between failed: " + e.getMessage());
        }

        return 0.0;
    }

    // Get total energy_use between dates
    public static double getEnergyUseBetween(int userId, LocalDate start, LocalDate end) {
        String sql = """
            SELECT SUM(energy_use) AS total
            FROM energy_use_overview
            WHERE user_id = ?
            AND start_date >= ?
            AND end_date <= ?
        """;

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            pstmt.setString(2, start.toString());
            pstmt.setString(3, end.toString());

            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) return rs.getDouble("total");

        } catch (SQLException e) {
            System.err.println("Get energy use between failed: " + e.getMessage());
        }

        return 0.0;
    }

    // Get solar_cost for a specific date
    public static double getSolarCostByDate(int userId, LocalDate date) {
        String sql = """
            SELECT SUM(solar_cost) AS total
            FROM energy_use_overview
            WHERE user_id = ?
            AND start_date <= ?
            AND end_date >= ?
        """;

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            pstmt.setString(2, date.toString());
            pstmt.setString(3, date.toString());

            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) return rs.getDouble("total");

        } catch (SQLException e) {
            System.err.println("Get solar cost by date failed: " + e.getMessage());
        }

        return 0.0;
    }

    public static double getBillByHour(int userId, LocalDate date, int hour) {
        String sql = """
        SELECT SUM(solar_cost) AS total
        FROM energy_use_overview
        WHERE user_id = ?
        AND start_date <= ?
        AND end_date >= ?
        AND hour = ?
    """;

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            pstmt.setString(2, date.toString());
            pstmt.setString(3, date.toString());
            pstmt.setInt(4, hour);

            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) return rs.getDouble("total");

        } catch (SQLException e) {
            System.err.println("Get bill by hour failed: " + e.getMessage());
        }
        return 0.0;
    }

    public static double getEnergyUseByHour(int userId, LocalDate date, int hour) {
        String sql = """
        SELECT SUM(energy_use) AS total
        FROM energy_use_overview
        WHERE user_id = ?
        AND start_date <= ?
        AND end_date >= ?
        AND hour = ?
    """;

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            pstmt.setString(2, date.toString());
            pstmt.setString(3, date.toString());
            pstmt.setInt(4, hour);

            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) return rs.getDouble("total");

        } catch (SQLException e) {
            System.err.println("Get energy use by hour failed: " + e.getMessage());
        }
        return 0.0;
    }

    // Get energy_use for a specific date
    public static double getEnergyUseByDate(int userId, LocalDate date) {
        String sql = """
            SELECT SUM(energy_use) AS total
            FROM energy_use_overview
            WHERE user_id = ?
            AND start_date <= ?
            AND end_date >= ?
        """;

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            pstmt.setString(2, date.toString());
            pstmt.setString(3, date.toString());

            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) return rs.getDouble("total");

        } catch (SQLException e) {
            System.err.println("Get energy use by date failed: " + e.getMessage());
        }

        return 0.0;
    }

    // Get the latest solar_cost entry (for weekly overview)
    public static double getLatestSolarCost(int userId) {
        String sql = "SELECT solar_cost FROM energy_use_overview WHERE user_id = ? ORDER BY end_date DESC LIMIT 1";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) return rs.getDouble("solar_cost");

        } catch (SQLException e) {
            System.err.println("Get latest solar cost failed: " + e.getMessage());
        }

        return 0.0;
    }

    // Get total solar_cost for the last 30 days
    public static double getMonthlySolarCost(int userId) {
        String sql = "SELECT SUM(solar_cost) AS total FROM energy_use_overview WHERE user_id = ? AND start_date >= date('now', '-30 days')";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) return rs.getDouble("total");

        } catch (SQLException e) {
            System.err.println("Get monthly solar cost failed: " + e.getMessage());
        }

        return 0.0;
    }

    // Get total energy_use for the last 30 days
    public static double getMonthlyEnergyUse(int userId) {
        String sql = "SELECT SUM(energy_use) AS total FROM energy_use_overview WHERE user_id = ? AND start_date >= date('now', '-30 days')";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) return rs.getDouble("total");

        } catch (SQLException e) {
            System.err.println("Get monthly energy use failed: " + e.getMessage());
        }

        return 0.0;
    }
}