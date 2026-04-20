package app.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ApplianceTimerDatabase {

    public static boolean addSchedule(int applianceId, String onTime, String offTime) {
        String sql = "INSERT INTO appliances_timer (appliance_id, enabled, on_time, off_time) VALUES (?, 1, ?, ?)";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, applianceId);
            pstmt.setString(2, onTime);
            pstmt.setString(3, offTime);
            pstmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.err.println("Add schedule failed: " + e.getMessage());
            return false;
        }
    }

    public static boolean removeSchedule(int scheduleId) {
        String sql = "DELETE FROM appliances_timer WHERE id = ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, scheduleId);
            pstmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.err.println("Remove schedule failed: " + e.getMessage());
            return false;
        }
    }

    public static boolean toggleSchedule(int scheduleId) {
        String sql = "UPDATE appliances_timer SET enabled = CASE WHEN enabled = 0 THEN 1 ELSE 0 END WHERE id = ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, scheduleId);
            pstmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.err.println("Toggle schedule failed: " + e.getMessage());
            return false;
        }
    }

    public static String getOnTime(int applianceId) {
        String sql = "SELECT on_time FROM appliances_timer WHERE appliance_id = ? AND enabled = 1";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, applianceId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getString("on_time");
            }

        } catch (SQLException e) {
            System.err.println("Get on time failed: " + e.getMessage());
        }

        return null;
    }

    public static String getOffTime(int applianceId) {
        String sql = "SELECT off_time FROM appliances_timer WHERE appliance_id = ? AND enabled = 1";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, applianceId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getString("off_time");
            }

        } catch (SQLException e) {
            System.err.println("Get off time failed: " + e.getMessage());
        }

        return null;
    }
}
