package app.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class SolarProductionDatabase {

    public static boolean addProduction(int userId, double energyGenerated) {
        String dateSql = "date('now', 'localtime', '-1 hour')";
        String hourSql = "CAST(strftime('%H', 'now', 'localtime', '-1 hour') AS INTEGER)";

        String insertProduction = "INSERT INTO solar_production (user_id, energy_generated, date, hour) " +
                "VALUES (?, ?, " + dateSql + ", " + hourSql + ")";

        try (Connection conn = DatabaseManager.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement ins = conn.prepareStatement(insertProduction)) {
                ins.setInt(1, userId);
                ins.setDouble(2, energyGenerated);
                ins.executeUpdate();
            }

            double batteryRemain = getBatteryRemainDirect(conn, userId);
            double batteryCapacity = getBatteryCapacityDirect(conn, userId);

            double lastHourConsumption = getLastHourEnergyConsumption(conn, userId);

            double available = energyGenerated + batteryRemain;
            double solarConsumption;
            if (lastHourConsumption > available) {
                solarConsumption = available;
            } else {
                solarConsumption = lastHourConsumption;
            }

            double newBatteryRemain = available - solarConsumption;
            if (newBatteryRemain > batteryCapacity) newBatteryRemain = batteryCapacity;
            if (newBatteryRemain < 0) newBatteryRemain = 0;

            String insertConsumption = "INSERT INTO solar_consumption_hourly (user_id, date, hour, energy_use) " +
                    "VALUES (?, " + dateSql + ", " + hourSql + ", ?)";

            String updateConsumption = "UPDATE solar_consumption_hourly SET energy_use = ? " +
                    "WHERE user_id = ? AND date = date('now', 'localtime', '-1 hour') " +
                    "AND hour = CAST(strftime('%H', 'now', 'localtime', '-1 hour') AS INTEGER)";

            boolean hasRow = hasConsumptionLastHour(conn, userId);
            if (hasRow) {
                try (PreparedStatement upd = conn.prepareStatement(updateConsumption)) {
                    upd.setDouble(1, solarConsumption);
                    upd.setInt(2, userId);
                    upd.executeUpdate();
                }
            } else {
                try (PreparedStatement ins = conn.prepareStatement(insertConsumption)) {
                    ins.setInt(1, userId);
                    ins.setDouble(2, solarConsumption);
                    ins.executeUpdate();
                }
            }

            try (PreparedStatement upd = conn.prepareStatement("UPDATE users SET battery_remain = ? WHERE id = ?")) {
                upd.setDouble(1, newBatteryRemain);
                upd.setInt(2, userId);
                upd.executeUpdate();
            }

            conn.commit();
            return true;

        } catch (SQLException e) {
            System.err.println("Add solar production failed: " + e.getMessage());
            return false;
        }
    }

    public static boolean hasProductionThisHour(int userId) {
        String sql = "SELECT 1 FROM solar_production WHERE user_id = ? " +
                "AND date = date('now', 'localtime') " +
                "AND hour = CAST(strftime('%H', 'now', 'localtime') AS INTEGER) LIMIT 1";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next();
            }

        } catch (SQLException e) {
            System.err.println("Check production this hour failed: " + e.getMessage());
        }

        return false;
    }

    private static double getBatteryRemainDirect(Connection conn, int userId) {
        String sql = "SELECT battery_remain FROM users WHERE id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) return rs.getDouble("battery_remain");
            }
        } catch (SQLException e) {
            System.err.println("Get battery remain failed: " + e.getMessage());
        }
        return 0.0;
    }

    private static double getBatteryCapacityDirect(Connection conn, int userId) {
        String sql = "SELECT battery_size FROM users WHERE id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) return rs.getDouble("battery_size");
            }
        } catch (SQLException e) {
            System.err.println("Get battery capacity failed: " + e.getMessage());
        }
        return 0.0;
    }

    private static boolean hasConsumptionLastHour(Connection conn, int userId) {
        String sql = "SELECT 1 FROM solar_consumption_hourly WHERE user_id = ? " +
                "AND date = date('now', 'localtime', '-1 hour') " +
                "AND hour = CAST(strftime('%H', 'now', 'localtime', '-1 hour') AS INTEGER) LIMIT 1";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            System.err.println("Check consumption last hour failed: " + e.getMessage());
        }

        return false;
    }

    private static double getLastHourEnergyConsumption(Connection conn, int userId) {
        String sql = "SELECT COALESCE(energy_use, 0) AS total " +
                "FROM energy_consumption_hourly " +
                "WHERE user_id = ? AND appliance_id IS NULL " +
                "AND date = date('now', 'localtime', '-1 hour') " +
                "AND hour = CAST(strftime('%H', 'now', 'localtime', '-1 hour') AS INTEGER)";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) return rs.getDouble("total");
            }
        } catch (SQLException e) {
            System.err.println("Get last hour energy consumption failed: " + e.getMessage());
        }

        return 0.0;
    }

    public static double getLatest(int userId) {
        String sql = "SELECT energy_generated FROM solar_production WHERE user_id = ? ORDER BY date DESC, hour DESC LIMIT 1";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) return rs.getDouble("energy_generated");
            }
        } catch (SQLException e) {
            System.err.println("Get latest solar production failed: " + e.getMessage());
        }
        return 0.0;
    }
}