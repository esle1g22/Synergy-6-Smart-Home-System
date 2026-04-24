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

    public static int getOrCreateGroup(String name, int userId) {
        String selectSql = "SELECT id FROM appliance_group WHERE LOWER(name) = LOWER(?) AND user_id = ?";
        String insertSql = "INSERT INTO appliance_group (name, user_id) VALUES (?, ?)";

        try (Connection conn = DatabaseManager.getConnection()) {

            try (PreparedStatement selectStmt = conn.prepareStatement(selectSql)) {
                selectStmt.setString(1, name);
                selectStmt.setInt(2, userId);
                ResultSet rs = selectStmt.executeQuery();

                if (rs.next()) {
                    return rs.getInt("id");
                }
            }

            try (PreparedStatement insertStmt = conn.prepareStatement(insertSql, PreparedStatement.RETURN_GENERATED_KEYS)) {
                insertStmt.setString(1, name);
                insertStmt.setInt(2, userId);
                insertStmt.executeUpdate();

                ResultSet keys = insertStmt.getGeneratedKeys();
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }

        } catch (SQLException e) {
            System.err.println("Get or create group failed: " + e.getMessage());
        }

        return 0;
    }

    public static String getGroupNameById(int groupId) {
        String sql = "SELECT name FROM appliance_group WHERE id = ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, groupId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getString("name");
            }

        } catch (SQLException e) {
            System.err.println("Get group name by ID failed: " + e.getMessage());
        }

        return "Unassigned";
    }

    public static boolean deleteGroup(int groupId) {
        String sql = "DELETE FROM appliance_group WHERE id = ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, groupId);
            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Delete group failed: " + e.getMessage());
            return false;
        }
    }
}