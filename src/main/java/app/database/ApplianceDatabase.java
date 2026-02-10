package app.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ApplianceDatabase {

    public static boolean addAppliance(String name, int userId, int groupId) {
        String sql = "INSERT INTO appliances (name, user_id, group_id) VALUES (?, ?, ?)";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, name);
            pstmt.setInt(2, userId);
            if (groupId > 0) {
                pstmt.setInt(3, groupId);
            } else {
                pstmt.setNull(3, java.sql.Types.INTEGER);
            }
            pstmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.err.println("Add appliance failed: " + e.getMessage());
            return false;
        }
    }

    public static List<String> getApplianceNamesByUser(int userId) {
        String sql = "SELECT name FROM appliances WHERE user_id = ?";
        List<String> names = new ArrayList<>();

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                names.add(rs.getString("name"));
            }

        } catch (SQLException e) {
            System.err.println("Get appliances failed: " + e.getMessage());
        }

        return names;
    }

    public static boolean toggleAppliance(int applianceId) {
        String sql = "UPDATE appliances SET status = CASE WHEN status = 0 THEN 1 ELSE 0 END WHERE id = ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, applianceId);
            pstmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.err.println("Toggle appliance failed: " + e.getMessage());
            return false;
        }
    }

    public static boolean isLocked(int applianceId) {
        String sql = "SELECT lock_mode FROM appliances WHERE id = ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, applianceId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt("lock_mode") == 1;
            }

        } catch (SQLException e) {
            System.err.println("Check lock failed: " + e.getMessage());
        }

        return false;
    }
}