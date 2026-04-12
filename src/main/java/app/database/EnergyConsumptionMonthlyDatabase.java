package app.database;

import javafx.scene.chart.XYChart;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class EnergyConsumptionMonthlyDatabase {

    public static List<XYChart.Data<String, Number>> getRecent(int userId, int count) {
        List<XYChart.Data<String, Number>> result = new ArrayList<>();
        if (count <= 0) return result;

        Map<String, Double> map = new HashMap<>();
        String sql = "SELECT year, month, energy_use FROM energy_consumption_monthly " +
                "WHERE user_id = ? ORDER BY year DESC, month DESC LIMIT ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            pstmt.setInt(2, count);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    map.put(rs.getInt("year") + "-" + rs.getInt("month"), rs.getDouble("energy_use"));
                }
            }
        } catch (SQLException e) {
            System.err.println("Get recent monthly failed: " + e.getMessage());
        }

        LocalDate thisMonth = LocalDate.now().withDayOfMonth(1);
        for (int i = count; i >= 1; i--) {
            LocalDate m = thisMonth.minusMonths(i);
            String key = m.getYear() + "-" + m.getMonthValue();
            double value = map.getOrDefault(key, 0.0);
            String label = String.format("%2d %s", m.getDayOfMonth(),
                    m.getMonth().getDisplayName(TextStyle.SHORT, Locale.ENGLISH).toUpperCase());
            result.add(new XYChart.Data<>(label, value));
        }
        return result;
    }
}