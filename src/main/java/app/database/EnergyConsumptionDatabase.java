package app.database;

import app.model.PowerData;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.Map;

public class EnergyConsumptionDatabase {

    public static boolean addRecord(int applianceId, double consumption) {
        String sql = "INSERT INTO energy_consumption (appliance_id, consumption) VALUES (?, ?)";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, applianceId);
            pstmt.setDouble(2, consumption);
            pstmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.err.println("Add consumption record failed: " + e.getMessage());
            return false;
        }
    }

    public static boolean importPowerData(int applianceId, List<PowerData> dataList) {
        if (dataList == null || dataList.isEmpty()) {
            return true;
        }

        String sql = "INSERT INTO energy_consumption (appliance_id, consumption, start_time, end_time) VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseManager.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                for (PowerData data : dataList) {
                    pstmt.setInt(1, applianceId);
                    pstmt.setDouble(2, data.getValue());
                    pstmt.setString(3, data.getStartDateTime().toString());
                    pstmt.setString(4, data.getEndDateTime().toString());
                    pstmt.addBatch();
                }
                pstmt.executeBatch();
                conn.commit();
                return true;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }

        } catch (SQLException e) {
            System.err.println("Import power data failed: " + e.getMessage());
            return false;
        }
    }

    public static double getTotalByAppliance(int applianceId) {
        String sql = "SELECT SUM(consumption) AS total FROM energy_consumption WHERE appliance_id = ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, applianceId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getDouble("total");
            }

        } catch (SQLException e) {
            System.err.println("Get total consumption failed: " + e.getMessage());
        }

        return 0.0;
    }

    public static double getTotalByUser(int userId) {
        String sql = "SELECT SUM(ec.consumption) AS total FROM energy_consumption ec JOIN appliances a ON ec.appliance_id = a.id WHERE a.user_id = ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getDouble("total");
            }

        } catch (SQLException e) {
            System.err.println("Get user total consumption failed: " + e.getMessage());
        }

        return 0.0;
    }

    public static ArrayList<Map.Entry<String, Double>> getTop3AppliancesByUser(int userId) {
        ArrayList<Map.Entry<String, Double>> list = new ArrayList<>();
        String sql = "SELECT name, SUM(total) AS total FROM ( " +
                "  SELECT a.id AS id, a.name AS name, SUM(ec.consumption) AS total " +
                "  FROM energy_consumption ec JOIN appliances a ON ec.appliance_id = a.id " +
                "  WHERE a.user_id = ? AND strftime('%Y-%m-%d %H', ec.start_time) = strftime('%Y-%m-%d %H', 'now', 'localtime') " +
                "  GROUP BY a.id, a.name " +
                "  UNION ALL " +
                "  SELECT a.id AS id, a.name AS name, SUM(eh.energy_use) AS total " +
                "  FROM energy_consumption_hourly eh JOIN appliances a ON eh.appliance_id = a.id " +
                "  WHERE a.user_id = ? AND eh.appliance_id IS NOT NULL AND eh.date = date('now', 'localtime') " +
                "  GROUP BY a.id, a.name " +
                ") GROUP BY id, name ORDER BY total DESC LIMIT 3";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            pstmt.setInt(2, userId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    list.add(new AbstractMap.SimpleEntry<>(rs.getString("name"), rs.getDouble("total")));
                }
            }

        } catch (SQLException e) {
            System.err.println("Get top 3 appliances failed: " + e.getMessage());
        }

        return list;
    }

    public static double getOtherTotalByUser(int userId) {
        String sql = "SELECT COALESCE(SUM(total), 0) AS others FROM ( " +
                "  SELECT id, SUM(total) AS total FROM ( " +
                "    SELECT a.id AS id, SUM(ec.consumption) AS total " +
                "    FROM energy_consumption ec JOIN appliances a ON ec.appliance_id = a.id " +
                "    WHERE a.user_id = ? AND strftime('%Y-%m-%d %H', ec.start_time) = strftime('%Y-%m-%d %H', 'now', 'localtime') " +
                "    GROUP BY a.id " +
                "    UNION ALL " +
                "    SELECT a.id AS id, SUM(eh.energy_use) AS total " +
                "    FROM energy_consumption_hourly eh JOIN appliances a ON eh.appliance_id = a.id " +
                "    WHERE a.user_id = ? AND eh.appliance_id IS NOT NULL AND eh.date = date('now', 'localtime') " +
                "    GROUP BY a.id " +
                "  ) GROUP BY id ORDER BY total DESC LIMIT -1 OFFSET 3 " +
                ")";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            pstmt.setInt(2, userId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("others");
                }
            }

        } catch (SQLException e) {
            System.err.println("Get other total failed: " + e.getMessage());
        }

        return 0.0;
    }
    public static double getCurrentByUser(int userId) {
        String sql = "SELECT ec.consumption FROM energy_consumption ec JOIN appliances a ON ec.appliance_id = a.id WHERE a.user_id = ? ORDER BY ec.start_time DESC LIMIT 1";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) return rs.getDouble("consumption");
            }
        } catch (SQLException e) {
            System.err.println("Get current consumption failed: " + e.getMessage());
        }
        return 0.0;
    }
}