package app.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class NotificationDatabase {

    public static boolean addNotification(int userId, String message) {
        String sql = "INSERT INTO notifications (user_id, message) VALUES (?, ?)";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            pstmt.setString(2, message);
            pstmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.err.println("Add notification failed: " + e.getMessage());
            return false;
        }
    }

    public static List<String> getByUser(int userId) {
        String sql = "SELECT message FROM notifications WHERE user_id = ? ORDER BY created_at DESC";
        List<String> messages = new ArrayList<>();

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                messages.add(rs.getString("message"));
            }

        } catch (SQLException e) {
            System.err.println("Get notifications failed: " + e.getMessage());
        }

        return messages;
    }

    public static boolean deleteNotification(int notificationId) {
        String sql = "DELETE FROM notifications WHERE id = ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, notificationId);
            pstmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.err.println("Delete notification failed: " + e.getMessage());
            return false;
        }
    }
}
