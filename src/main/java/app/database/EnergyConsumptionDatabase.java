package app.database;

import app.model.PowerData;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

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

        String sql = "INSERT INTO energy_consumption (appliance_id, consumption, recorded_at, end_time) VALUES (?, ?, ?, ?)";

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
}