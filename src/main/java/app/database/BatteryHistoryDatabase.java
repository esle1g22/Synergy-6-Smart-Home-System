package app.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class BatteryHistoryDatabase {

    public static boolean addRecord(int batteryId, double level) {
        String sql = "INSERT INTO battery_history (battery_id, battery_level) VALUES (?, ?)";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, batteryId);
            pstmt.setDouble(2, level);
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("Add battery history failed: " + e.getMessage());
            return false;
        }
    }

    public static List<Map.Entry<String, Double>> getRecent(int batteryId, int count) {
        List<Map.Entry<String, Double>> list = new ArrayList<>();
        if (count <= 0) return list;
        String sql = "SELECT recorded_at, battery_level FROM battery_history WHERE battery_id = ? ORDER BY recorded_at DESC LIMIT ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, batteryId);
            pstmt.setInt(2, count);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    list.add(0, new AbstractMap.SimpleEntry<>(rs.getString("recorded_at"), rs.getDouble("battery_level")));
                }
            }
        } catch (SQLException e) {
            System.err.println("Get recent battery history failed: " + e.getMessage());
        }
        return list;
    }
}