package app.database;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SuggestionDatabase {

    // ✅ Get all unviewed suggestions from database, ordered by created_at
    public static List<Suggestion> getAllUnviewed() {
        String sql = "SELECT * FROM suggestions WHERE is_viewed = 0 ORDER BY created_at ASC";
        List<Suggestion> suggestions = new ArrayList<>();

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                int id = rs.getInt("id");
                String message = rs.getString("message");
                suggestions.add(new Suggestion(
                        rs.getInt("id"),
                        rs.getInt("user_id"),
                        rs.getString("message"),
                        rs.getDouble("potential_saving")
                ));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return suggestions;
    }

    // ✅ Mark a suggestion as viewed
    public static boolean markAsViewed(int suggestionId) {
        String sql = "UPDATE suggestions SET is_viewed = 1 WHERE id = ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, suggestionId);
            pstmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static List<Suggestion> getUnviewedByUserId(int userId) {
        List<Suggestion> list = new ArrayList<>();
        String sql = "SELECT * FROM suggestions WHERE user_id = ? AND is_viewed = 0 ORDER BY potential_saving DESC";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);

            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                list.add(new Suggestion(
                        rs.getInt("id"),
                        rs.getInt("user_id"),
                        rs.getString("message"),
                        rs.getDouble("potential_saving")
                ));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }

    public static List<Suggestion> getSuggestionsForToday(int userId) {
        List<Suggestion> list = new ArrayList<>();

        String sql = """
        SELECT * 
        FROM suggestions 
        WHERE user_id = ? 
          AND DATE(created_at) = DATE('now') 
          AND is_viewed = 0
        ORDER BY id ASC
        """;

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                list.add(new Suggestion(
                        rs.getInt("id"),
                        rs.getInt("user_id"),
                        rs.getString("message"),
                        rs.getDouble("potential_saving")
                ));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }

    // ✅ Suggestion class to hold ID + message
    public static class Suggestion {
        private final int id;
        private final int userId;
        private final String message;
        private final double potentialSaving;

        public Suggestion(int id, int userId, String message, double potentialSaving) {
            this.id = id;
            this.userId = userId;
            this.message = message;
            this.potentialSaving = potentialSaving;
        }

        public int getId() {
            return id;
        }

        public int getUserId() {
            return userId;
        }

        public String getMessage() {
            return message;
        }

        public double getPotentialSaving() {
            return potentialSaving;
        }
    }
}