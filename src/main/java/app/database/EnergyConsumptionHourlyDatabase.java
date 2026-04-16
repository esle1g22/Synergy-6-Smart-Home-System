package app.database;

import javafx.scene.chart.XYChart;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class EnergyConsumptionHourlyDatabase {

    public static List<XYChart.Data<String, Number>> getRecent(int userId, int count) {
        List<XYChart.Data<String, Number>> result = new ArrayList<>();
        if (count <= 0) return result;

        Map<String, Double> map = new HashMap<>();
        String sql = "SELECT date, hour, energy_use FROM energy_consumption_hourly " +
                "WHERE user_id = ? AND appliance_id IS NULL ORDER BY date DESC, hour DESC LIMIT ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            pstmt.setInt(2, count);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    map.put(rs.getString("date").substring(0, 10) + " " + rs.getInt("hour"), rs.getDouble("energy_use"));
                }
            }
        } catch (SQLException e) {
            System.err.println("Get recent hourly failed: " + e.getMessage());
        }

        LocalDateTime now = LocalDateTime.now().withMinute(0).withSecond(0).withNano(0);
        for (int i = count - 1; i >= 0; i--) {
            LocalDateTime t = now.minusHours(i);
            String key = t.toLocalDate() + " " + t.getHour();
            double value = map.getOrDefault(key, 0.0);
            int h = t.getHour();
            String label;
            if (h == 0) label = "12am";
            else if (h < 12) label = h + "am";
            else if (h == 12) label = "12pm";
            else label = (h - 12) + "pm";
            result.add(new XYChart.Data<>(label, value));
        }
        return result;
    }
}