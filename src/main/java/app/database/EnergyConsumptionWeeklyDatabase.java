package app.database;

import javafx.scene.chart.XYChart;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class EnergyConsumptionWeeklyDatabase {

    public static List<XYChart.Data<String, Number>> getRecent(int userId, int count) {
        List<XYChart.Data<String, Number>> result = new ArrayList<>();
        if (count <= 0) return result;

        Map<String, Double> map = new HashMap<>();
        String sql = "SELECT week_start, energy_use FROM energy_consumption_weekly " +
                "WHERE user_id = ? ORDER BY week_start DESC LIMIT ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            pstmt.setInt(2, count);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    map.put(rs.getString("week_start").substring(0, 10), rs.getDouble("energy_use"));
                }
            }
        } catch (SQLException e) {
            System.err.println("Get recent weekly failed: " + e.getMessage());
        }

        LocalDate thisMonday = LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        for (int i = count - 1; i >= 0; i--) {
            LocalDate weekStart = thisMonday.minusWeeks(i);
            double value = map.getOrDefault(weekStart.toString(), 0.0);
            String label = String.format("%2d %s", weekStart.getDayOfMonth(),
                    weekStart.getMonth().getDisplayName(TextStyle.SHORT, Locale.ENGLISH).toUpperCase());
            result.add(new XYChart.Data<>(label, value));
        }
        return result;
    }
}