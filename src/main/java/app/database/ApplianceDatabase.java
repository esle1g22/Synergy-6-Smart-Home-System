package app.database;

import app.model.Appliance;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ApplianceDatabase {

    public static boolean addAppliance(String name, String picture, int userId, int groupId, int status, double powerConsumption) {
        String sql = "INSERT INTO appliances (name, picture, user_id, group_id, status, power_consumption) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, name);
            pstmt.setString(2, picture);
            pstmt.setInt(3, userId);

            if (groupId > 0) {
                pstmt.setInt(4, groupId);
            } else {
                pstmt.setNull(4, java.sql.Types.INTEGER);
            }

            pstmt.setInt(5, status);
            pstmt.setDouble(6, powerConsumption);

            pstmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.err.println("Add appliance failed: " + e.getMessage());
            return false;
        }
    }

    public static List<String> getApplianceNamesByUser(int userId) {
        String sql = "SELECT name FROM appliances WHERE user_id = ?";
        List<String> names = new ArrayList<>();

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                names.add(rs.getString("name"));
            }

        } catch (SQLException e) {
            System.err.println("Get appliances failed: " + e.getMessage());
        }

        return names;
    }

    public static List<Integer> getApplianceIdsByUser(int userId) {
        String sql = "SELECT id FROM appliances WHERE user_id = ?";
        List<Integer> ids = new ArrayList<>();

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    ids.add(rs.getInt("id"));
                }
            }

        } catch (SQLException e) {
            System.err.println("Get appliance IDs failed: " + e.getMessage());
        }

        return ids;
    }

    public static String getIpById(int applianceId) {
        String sql = "SELECT ip_address FROM appliances WHERE id = ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, applianceId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("ip_address");
                }
            }

        } catch (SQLException e) {
            System.err.println("Get IP by ID failed: " + e.getMessage());
        }

        return null;
    }

    public static boolean updateIpById(int applianceId, String ipAddress) {
        String sql = "UPDATE appliances SET ip_address = ? WHERE id = ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, ipAddress);
            pstmt.setInt(2, applianceId);
            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Update IP by ID failed: " + e.getMessage());
            return false;
        }
    }

    public static boolean toggleAppliance(int applianceId) {
        String sql = "UPDATE appliances SET status = CASE WHEN status = 0 THEN 1 ELSE 0 END WHERE id = ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, applianceId);
            pstmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.err.println("Toggle appliance failed: " + e.getMessage());
            return false;
        }
    }

    public static boolean isLocked(int applianceId) {
        String sql = "SELECT lock_mode FROM appliances WHERE id = ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, applianceId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt("lock_mode") == 1;
            }

        } catch (SQLException e) {
            System.err.println("Check lock failed: " + e.getMessage());
        }

        return false;
    }

    public static List<String> getTopFiveByConsumption(String username) {
        String sql = "SELECT a.name FROM appliances a JOIN users u ON a.user_id = u.id WHERE u.username = ? ORDER BY a.power_consumption DESC LIMIT 5";
        List<String> names = new ArrayList<>();

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                names.add(rs.getString("name"));
            }

        } catch (SQLException e) {
            System.err.println("Get top five failed: " + e.getMessage());
        }

        return names;
    }

    public static double getTotalPowerConsumed(String username) {
        String sql = "SELECT SUM(a.power_consumption) AS total FROM appliances a JOIN users u ON a.user_id = u.id WHERE u.username = ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getDouble("total");
            }

        } catch (SQLException e) {
            System.err.println("Get total power failed: " + e.getMessage());
        }

        return 0.0;
    }

    public static boolean resetAllPowerConsumption(String username) {
        String sql = "UPDATE appliances SET power_consumption = 0.0 WHERE user_id = (SELECT id FROM users WHERE username = ?)";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);
            pstmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.err.println("Reset power consumption failed: " + e.getMessage());
            return false;
        }
    }

    public static String getIpByMac(String macAddress) {
        String sql = "SELECT ip_address FROM appliances WHERE mac_address = ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, macAddress);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getString("ip_address");
            }

        } catch (SQLException e) {
            System.err.println("Get IP by MAC failed: " + e.getMessage());
        }

        return null;
    }

    public static boolean insertMacAndIp(String macAddress, String ipAddress) {
        String checkSql = "SELECT id FROM appliances WHERE mac_address = ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {

            checkStmt.setString(1, macAddress);
            ResultSet rs = checkStmt.executeQuery();

            if (rs.next()) {
                return false;
            }

            String updateSql = "UPDATE appliances SET mac_address = ?, ip_address = ? WHERE mac_address IS NULL LIMIT 1";
            PreparedStatement updateStmt = conn.prepareStatement(updateSql);
            updateStmt.setString(1, macAddress);
            updateStmt.setString(2, ipAddress);
            int rows = updateStmt.executeUpdate();
            return rows > 0;

        } catch (SQLException e) {
            System.err.println("Insert MAC and IP failed: " + e.getMessage());
            return false;
        }
    }

    public static List<Appliance> getAllAppliancesByUser(int userId) {
        String sql = "SELECT * FROM appliances WHERE user_id = ?";
        List<Appliance> appliances = new ArrayList<>();

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                appliances.add(new Appliance(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("picture"),
                        rs.getString("mac_address"),
                        rs.getString("ip_address"),
                        rs.getInt("group_id"),
                        rs.getInt("user_id"),
                        rs.getInt("status"),
                        rs.getInt("lock_mode"),
                        rs.getDouble("power_consumption")
                ));
            }

        } catch (SQLException e) {
            System.err.println("Get all appliances failed: " + e.getMessage());
        }

        return appliances;
    }

    public static boolean deleteAppliance(int applianceId) {
        String sql = "DELETE FROM appliances WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, applianceId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Delete appliance failed: " + e.getMessage());
            return false;
        }
    }

    public static boolean updateApplianceStatus(int applianceId, int status) {
        String sql = "UPDATE appliances SET status = ? WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, status);
            pstmt.setInt(2, applianceId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Update appliance status failed: " + e.getMessage());
            return false;
        }
    }
}