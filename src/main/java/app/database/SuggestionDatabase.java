package app.database;

import app.model.Suggestion;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;

public class SuggestionDatabase {

    public static ArrayList<Suggestion> getAllByUser(int userId) {
        ArrayList<Suggestion> list = new ArrayList<>();
        String sql = "SELECT id, user_id, message, potential_saving, is_viewed, created_at " +
                "FROM suggestions WHERE user_id = ? ORDER BY created_at DESC";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    String createdAtStr = rs.getString("created_at");
                    LocalDateTime createdAt = createdAtStr == null
                            ? null
                            : LocalDateTime.parse(createdAtStr.replace(" ", "T"));
                    list.add(new Suggestion(
                            rs.getInt("id"),
                            rs.getInt("user_id"),
                            rs.getString("message"),
                            rs.getDouble("potential_saving"),
                            rs.getInt("is_viewed") == 1,
                            createdAt
                    ));
                }
            }

        } catch (SQLException e) {
            System.err.println("Get all suggestions failed: " + e.getMessage());
        }

        return list;
    }

    public static void deleteById(int suggestionId) {
        String sql = "DELETE FROM suggestions WHERE id = ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, suggestionId);
            pstmt.executeUpdate();

        } catch (SQLException e) {
            System.err.println("Delete suggestion failed: " + e.getMessage());
        }
    }

    public static boolean addSuggestion(int userId, String message) {
        String sql = "INSERT INTO suggestions (user_id, message) VALUES (?, ?)";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            pstmt.setString(2, message);
            pstmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.err.println("Add suggestion failed: " + e.getMessage());
            return false;
        }
    }
}