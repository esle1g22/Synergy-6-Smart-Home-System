package app.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ApplianceGroupDatabase {

    public static boolean addGroup(String name, int userId) {
        String sql = "INSERT INTO appliance_group (name, user_id) VALUES (?, ?)";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, name);
            pstmt.setInt(2, userId);
            pstmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.err.println("Add group failed: " + e.getMessage());
            return false;
        }
    }

    public static List<String> getGroupNamesByUser(int userId) {
        String sql = "SELECT name FROM appliance_group WHERE user_id = ?";
        List<String> names = new ArrayList<>();

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                names.add(rs.getString("name"));
            }

        } catch (SQLException e) {
            System.err.println("Get groups failed: " + e.getMessage());
        }

        return names;
    }

    public static boolean renameGroup(int groupId, String newName) {
        String sql = "UPDATE appliance_group SET name = ? WHERE id = ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, newName);
            pstmt.setInt(2, groupId);
            pstmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.err.println("Rename group failed: " + e.getMessage());
            return false;
        }
    }
}