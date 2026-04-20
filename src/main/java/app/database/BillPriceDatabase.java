package app.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class BillPriceDatabase {

    public static List<Double> getGeneralTariff() {
        List<Double> rates = new ArrayList<>();
        String sql = "SELECT general_1, general_2, general_3, general_4, general_5, " +
                "general_6, general_7, general_8, general_9, general_10 FROM electricity_price WHERE id = 1";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            if (rs.next()) {
                for (int i = 1; i <= 10; i++) {
                    rates.add(rs.getDouble("general_" + i));
                }
            }

        } catch (SQLException e) {
            System.err.println("Get general tariff failed: " + e.getMessage());
        }

        return rates;
    }

    public static int getPeakHourStart() {
        String sql = "SELECT peak_hour_start FROM electricity_price WHERE id = 1";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            if (rs.next()) {
                return rs.getInt("peak_hour_start");
            }

        } catch (SQLException e) {
            System.err.println("Get peak hour start failed: " + e.getMessage());
        }

        return 14;
    }

    public static int getPeakHourEnd() {
        String sql = "SELECT peak_hour_end FROM electricity_price WHERE id = 1";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            if (rs.next()) {
                return rs.getInt("peak_hour_end");
            }

        } catch (SQLException e) {
            System.err.println("Get peak hour end failed: " + e.getMessage());
        }

        return 22;
    }

    public static List<Double> getTouTariff() {
        List<Double> rates = new ArrayList<>();
        String sql = "SELECT off_peak_rate, peak_rate FROM electricity_price WHERE id = 1";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            if (rs.next()) {
                rates.add(rs.getDouble("off_peak_rate"));
                rates.add(rs.getDouble("peak_rate"));
            }

        } catch (SQLException e) {
            System.err.println("Get TOU tariff failed: " + e.getMessage());
        }

        return rates;
    }

    public static boolean updateAllPrices(List<Double> allPrices) {
        if (allPrices == null || allPrices.size() != 12) {
            return false;
        }

        String sql = "UPDATE electricity_price SET " +
                "general_1 = ?, general_2 = ?, general_3 = ?, general_4 = ?, general_5 = ?, " +
                "general_6 = ?, general_7 = ?, general_8 = ?, general_9 = ?, general_10 = ?, " +
                "off_peak_rate = ?, peak_rate = ? WHERE id = 1";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            for (int i = 0; i < 12; i++) {
                pstmt.setDouble(i + 1, allPrices.get(i));
            }
            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Update all prices failed: " + e.getMessage());
            return false;
        }
    }

    public static boolean updatePeakHourStart(int hour) {
        String sql = "UPDATE electricity_price SET peak_hour_start = ? WHERE id = 1";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, hour);
            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Update peak hour start failed: " + e.getMessage());
            return false;
        }
    }

    public static boolean updatePeakHourEnd(int hour) {
        String sql = "UPDATE electricity_price SET peak_hour_end = ? WHERE id = 1";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, hour);
            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Update peak hour end failed: " + e.getMessage());
            return false;
        }
    }
}