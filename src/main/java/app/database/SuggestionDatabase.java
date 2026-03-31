package app.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SuggestionDatabase {

    public static boolean addSuggestion(int userId, String message, double potentialSaving) {
        String sql = "INSERT INTO suggestions (user_id, message, potential_saving) VALUES (?, ?, ?)";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            pstmt.setString(2, message);
            pstmt.setDouble(3, potentialSaving);
            pstmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.err.println("Add suggestion failed: " + e.getMessage());
            return false;
        }
    }

    public static List<String> getUnviewedByUser(int userId) {
        String sql = "SELECT message FROM suggestions WHERE user_id = ? AND is_viewed = 0";
        List<String> messages = new ArrayList<>();

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                messages.add(rs.getString("message"));
            }

        } catch (SQLException e) {
            System.err.println("Get suggestions failed: " + e.getMessage());
        }

        return messages;
    }

    public static boolean markAsViewed(int suggestionId) {
        String sql = "UPDATE suggestions SET is_viewed = 1 WHERE id = ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, suggestionId);
            pstmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.err.println("Mark suggestion viewed failed: " + e.getMessage());
            return false;
        }
    }
}
