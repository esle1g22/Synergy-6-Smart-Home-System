package app.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

public class CompressionService {

    public static void runAll() {
        compressToHourly();
        compressToDaily();
        compressToWeekly();
        compressToMonthly();
    }

    public static void compressToHourly() {
        String selectTotals = "SELECT a.user_id, date(ec.start_time) AS d, " +
                "CAST(strftime('%H', ec.start_time) AS INTEGER) AS h, " +
                "ec.appliance_id, SUM(ec.consumption) AS total " +
                "FROM energy_consumption ec JOIN appliances a ON ec.appliance_id = a.id " +
                "WHERE strftime('%Y-%m-%d %H', ec.start_time) < strftime('%Y-%m-%d %H', 'now', 'localtime') " +
                "  AND NOT EXISTS ( " +
                "    SELECT 1 FROM energy_consumption_hourly eh " +
                "    WHERE eh.user_id = a.user_id " +
                "      AND eh.appliance_id = ec.appliance_id " +
                "      AND eh.date = date(ec.start_time) " +
                "      AND eh.hour = CAST(strftime('%H', ec.start_time) AS INTEGER) " +
                "  ) " +
                "GROUP BY a.user_id, d, h, ec.appliance_id";

        String insertPerAppliance = "INSERT INTO energy_consumption_hourly (user_id, appliance_id, date, hour, energy_use) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseManager.getConnection()) {
            conn.setAutoCommit(false);

            try (Statement sel = conn.createStatement();
                 ResultSet rs = sel.executeQuery(selectTotals);
                 PreparedStatement ins = conn.prepareStatement(insertPerAppliance)) {

                while (rs.next()) {
                    ins.setInt(1, rs.getInt("user_id"));
                    ins.setInt(2, rs.getInt("appliance_id"));
                    ins.setString(3, rs.getString("d"));
                    ins.setInt(4, rs.getInt("h"));
                    ins.setDouble(5, rs.getDouble("total"));
                    ins.executeUpdate();
                }
            }

            try (Statement s = conn.createStatement()) {
                s.execute("INSERT INTO energy_consumption_hourly (user_id, appliance_id, date, hour, energy_use) " +
                        "SELECT user_id, NULL, date, hour, SUM(energy_use) " +
                        "FROM energy_consumption_hourly " +
                        "WHERE appliance_id IS NOT NULL " +
                        "  AND (user_id, date, hour) NOT IN (SELECT user_id, date, hour FROM energy_consumption_hourly WHERE appliance_id IS NULL) " +
                        "GROUP BY user_id, date, hour");
            }

            conn.commit();
        } catch (SQLException e) {
            System.err.println("Compress to hourly failed: " + e.getMessage());
        }

        compressBillHourly();
    }

    private static void compressBillHourly() {
        List<Double> touTariff = BillPriceDatabase.getTouTariff();
        double offPeakRate = touTariff.size() == 2 ? touTariff.get(0) : 0.2443;
        double peakRate = touTariff.size() == 2 ? touTariff.get(1) : 0.2852;
        int peakStart = BillPriceDatabase.getPeakHourStart();
        int peakEnd = BillPriceDatabase.getPeakHourEnd();
        List<Double> generalTariff = BillPriceDatabase.getGeneralTariff();

        String selectNewHourly = "SELECT eh.user_id, eh.date, eh.hour, eh.energy_use " +
                "FROM energy_consumption_hourly eh " +
                "WHERE eh.appliance_id IS NULL " +
                "  AND NOT EXISTS ( " +
                "    SELECT 1 FROM bill_hourly bh " +
                "    WHERE bh.user_id = eh.user_id AND bh.date = eh.date AND bh.hour = eh.hour " +
                "  ) ORDER BY eh.user_id, eh.date, eh.hour";

        String insertBill = "INSERT INTO bill_hourly (user_id, date, hour, amount) VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseManager.getConnection();
             Statement sel = conn.createStatement();
             ResultSet rs = sel.executeQuery(selectNewHourly);
             PreparedStatement ins = conn.prepareStatement(insertBill)) {

            while (rs.next()) {
                int userId = rs.getInt("user_id");
                String date = rs.getString("date");
                int hour = rs.getInt("hour");
                double energyUse = rs.getDouble("energy_use");

                boolean isTOU = UserDatabase.isTimeOfUse(userId);
                double amount;

                if (isTOU) {
                    int dayOfWeek = getDayOfWeek(date);
                    boolean isWeekday = dayOfWeek >= 1 && dayOfWeek <= 5;
                    boolean isPeakHour = hour >= peakStart && hour < peakEnd;
                    double rate = (isWeekday && isPeakHour) ? peakRate : offPeakRate;
                    amount = energyUse * rate;
                } else {
                    double monthlyUsageSoFar = getMonthlyUsageSoFar(conn, userId, date, hour);
                    amount = calculateTieredBill(energyUse, monthlyUsageSoFar, generalTariff);
                }

                ins.setInt(1, userId);
                ins.setString(2, date);
                ins.setInt(3, hour);
                ins.setDouble(4, amount);
                ins.executeUpdate();
            }

        } catch (SQLException e) {
            System.err.println("Compress bill hourly failed: " + e.getMessage());
        }
    }

    private static double getMonthlyUsageSoFar(Connection conn, int userId, String date, int hour) {
        String sql = "SELECT COALESCE(SUM(energy_use), 0) AS total FROM energy_consumption_hourly " +
                "WHERE user_id = ? AND appliance_id IS NULL " +
                "AND strftime('%Y-%m', date) = strftime('%Y-%m', ?) " +
                "AND (date < ? OR (date = ? AND hour < ?))";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            pstmt.setString(2, date);
            pstmt.setString(3, date);
            pstmt.setString(4, date);
            pstmt.setInt(5, hour);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) return rs.getDouble("total");
            }
        } catch (SQLException e) {
            System.err.println("Get monthly usage so far failed: " + e.getMessage());
        }
        return 0.0;
    }

    private static double calculateTieredBill(double energyUse, double usageSoFar, List<Double> tiers) {
        if (tiers.size() != 10) {
            return energyUse * 0.2443;
        }

        double[] tierCaps = {100, 200, 300, 400, 500, 600, 700, 800, 900, Double.MAX_VALUE};
        double totalBill = 0.0;
        double remaining = energyUse;

        for (int i = 0; i < 10 && remaining > 0; i++) {
            double tierStart = (i == 0) ? 0 : tierCaps[i - 1];
            double tierEnd = tierCaps[i];

            if (usageSoFar >= tierEnd) {
                continue;
            }

            double availableInTier = tierEnd - Math.max(usageSoFar, tierStart);
            double usedInTier = Math.min(remaining, availableInTier);
            totalBill += usedInTier * tiers.get(i);
            remaining -= usedInTier;
            usageSoFar += usedInTier;
        }

        return totalBill;
    }

    private static int getDayOfWeek(String date) {
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement("SELECT CAST(strftime('%w', ?) AS INTEGER)")) {
            pstmt.setString(1, date);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Get day of week failed: " + e.getMessage());
        }
        return -1;
    }

    public static void compressToDaily() {
        try (Connection conn = DatabaseManager.getConnection(); Statement s = conn.createStatement()) {
            s.execute("INSERT INTO energy_consumption_daily (user_id, date, energy_use) " +
                    "SELECT user_id, date, SUM(energy_use) FROM energy_consumption_hourly " +
                    "WHERE appliance_id IS NULL AND date < date('now', 'localtime') " +
                    "  AND (user_id, date) NOT IN (SELECT user_id, date FROM energy_consumption_daily) " +
                    "GROUP BY user_id, date");
        } catch (SQLException e) {
            System.err.println("Compress to daily failed: " + e.getMessage());
        }

        compressBillDaily();
        compressSolarConsumptionDaily();
    }

    private static void compressBillDaily() {
        try (Connection conn = DatabaseManager.getConnection(); Statement s = conn.createStatement()) {
            s.execute("INSERT INTO bill_daily (user_id, date, amount) " +
                    "SELECT user_id, date, SUM(amount) FROM bill_hourly " +
                    "WHERE date < date('now', 'localtime') " +
                    "  AND (user_id, date) NOT IN (SELECT user_id, date FROM bill_daily) " +
                    "GROUP BY user_id, date");
        } catch (SQLException e) {
            System.err.println("Compress bill daily failed: " + e.getMessage());
        }
    }

    private static void compressSolarConsumptionDaily() {
        try (Connection conn = DatabaseManager.getConnection(); Statement s = conn.createStatement()) {
            s.execute("INSERT INTO solar_consumption_daily (user_id, date, energy_use) " +
                    "SELECT user_id, date, SUM(energy_use) FROM solar_consumption_hourly " +
                    "WHERE date < date('now', 'localtime') " +
                    "  AND (user_id, date) NOT IN (SELECT user_id, date FROM solar_consumption_daily) " +
                    "GROUP BY user_id, date");
        } catch (SQLException e) {
            System.err.println("Compress solar consumption daily failed: " + e.getMessage());
        }
    }

    public static void compressToWeekly() {
        try (Connection conn = DatabaseManager.getConnection(); Statement s = conn.createStatement()) {
            s.execute("INSERT INTO energy_consumption_weekly (user_id, week_start, energy_use) " +
                    "SELECT user_id, date(date, 'weekday 1', '-7 days') AS week_start, SUM(energy_use) " +
                    "FROM energy_consumption_daily " +
                    "WHERE date < date('now', 'localtime', 'weekday 1', '-7 days') " +
                    "  AND (user_id, date(date, 'weekday 1', '-7 days')) NOT IN (SELECT user_id, week_start FROM energy_consumption_weekly) " +
                    "GROUP BY user_id, week_start");
        } catch (SQLException e) {
            System.err.println("Compress to weekly failed: " + e.getMessage());
        }

        compressBillWeekly();
    }

    private static void compressBillWeekly() {
        try (Connection conn = DatabaseManager.getConnection(); Statement s = conn.createStatement()) {
            s.execute("INSERT INTO bill_weekly (user_id, week_start, amount) " +
                    "SELECT user_id, date(date, 'weekday 1', '-7 days') AS week_start, SUM(amount) " +
                    "FROM bill_daily " +
                    "WHERE date < date('now', 'localtime', 'weekday 1', '-7 days') " +
                    "  AND (user_id, date(date, 'weekday 1', '-7 days')) NOT IN (SELECT user_id, week_start FROM bill_weekly) " +
                    "GROUP BY user_id, week_start");
        } catch (SQLException e) {
            System.err.println("Compress bill weekly failed: " + e.getMessage());
        }
    }

    public static void compressToMonthly() {
        try (Connection conn = DatabaseManager.getConnection(); Statement s = conn.createStatement()) {
            s.execute("INSERT INTO energy_consumption_monthly (user_id, year, month, energy_use) " +
                    "SELECT user_id, CAST(strftime('%Y', week_start) AS INTEGER) AS y, CAST(strftime('%m', week_start) AS INTEGER) AS m, SUM(energy_use) " +
                    "FROM energy_consumption_weekly " +
                    "WHERE week_start < date('now', 'localtime', 'start of month') " +
                    "  AND (user_id, CAST(strftime('%Y', week_start) AS INTEGER), CAST(strftime('%m', week_start) AS INTEGER)) NOT IN (SELECT user_id, year, month FROM energy_consumption_monthly) " +
                    "GROUP BY user_id, y, m");
        } catch (SQLException e) {
            System.err.println("Compress to monthly failed: " + e.getMessage());
        }

        compressBillMonthly();
    }

    private static void compressBillMonthly() {
        try (Connection conn = DatabaseManager.getConnection(); Statement s = conn.createStatement()) {
            s.execute("INSERT INTO bill_monthly (user_id, year, month, amount) " +
                    "SELECT user_id, CAST(strftime('%Y', week_start) AS INTEGER) AS y, CAST(strftime('%m', week_start) AS INTEGER) AS m, SUM(amount) " +
                    "FROM bill_weekly " +
                    "WHERE week_start < date('now', 'localtime', 'start of month') " +
                    "  AND (user_id, CAST(strftime('%Y', week_start) AS INTEGER), CAST(strftime('%m', week_start) AS INTEGER)) NOT IN (SELECT user_id, year, month FROM bill_monthly) " +
                    "GROUP BY user_id, y, m");
        } catch (SQLException e) {
            System.err.println("Compress bill monthly failed: " + e.getMessage());
        }
    }
}