package app.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class TopApplianceListDatabase {

    public static boolean addEntry(int userId, int applianceId, double consumption) {
        String sql = "INSERT INTO top_appliance_list (user_id, appliance_id, consumption) VALUES (?, ?, ?)";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            pstmt.setInt(2, applianceId);
            pstmt.setDouble(3, consumption);
            pstmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.err.println("Add top appliance entry failed: " + e.getMessage());
            return false;
        }
    }

    public static List<String> getTopFive(int userId) {
        String sql = "SELECT a.name FROM top_appliance_list t JOIN appliances a ON t.appliance_id = a.id WHERE t.user_id = ? ORDER BY t.consumption DESC LIMIT 5";
        List<String> names = new ArrayList<>();

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                names.add(rs.getString("name"));
            }

        } catch (SQLException e) {
            System.err.println("Get top appliances failed: " + e.getMessage());
        }

        return names;
    }

    public static boolean updateList(int userId) {
        String deleteSql = "DELETE FROM top_appliance_list WHERE user_id = ?";
        String insertSql = "INSERT INTO top_appliance_list (user_id, appliance_id, consumption) SELECT a.user_id, a.id, SUM(ec.consumption) FROM energy_consumption ec JOIN appliances a ON ec.appliance_id = a.id WHERE a.user_id = ? GROUP BY a.id ORDER BY SUM(ec.consumption) DESC LIMIT 5";

        try (Connection conn = DatabaseManager.getConnection()) {

            PreparedStatement deleteStmt = conn.prepareStatement(deleteSql);
            deleteStmt.setInt(1, userId);
            deleteStmt.executeUpdate();

            PreparedStatement insertStmt = conn.prepareStatement(insertSql);
            insertStmt.setInt(1, userId);
            insertStmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.err.println("Update top appliance list failed: " + e.getMessage());
            return false;
        }
    }
}
