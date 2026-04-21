package app.database;

import app.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UserDatabase {

    public static User register(String username, String email, String password) {
        if (usernameExists(username) || emailExists(email)) {
            return null;
        }

        String sql = "INSERT INTO users (username, email, password, role) VALUES (?, ?, ?, 'user')";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);
            pstmt.setString(2, email);
            pstmt.setString(3, password);
            pstmt.executeUpdate();

            return login(username, password);

        } catch (SQLException e) {
            System.err.println("Registration failed: " + e.getMessage());
            return null;
        }
    }

    public static User login(String username, String password) {
        String sql = "SELECT id, username, email, role, postal_code, is_timeofuse, solar_implementation, solar_size, battery_implementation, battery_size, battery_remain FROM users WHERE username = ? AND password = ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);
            pstmt.setString(2, password);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return new User(
                        rs.getInt("id"),
                        rs.getString("username"),
                        rs.getString("email"),
                        rs.getString("role"),
                        rs.getString("postal_code"),
                        rs.getInt("is_timeofuse") == 1,
                        rs.getInt("solar_implementation") == 1,
                        rs.getDouble("solar_size"),
                        rs.getInt("battery_implementation") == 1,
                        rs.getDouble("battery_size"),
                        rs.getDouble("battery_remain")
                );
            }

        } catch (SQLException e) {
            System.err.println("Login failed: " + e.getMessage());
        }

        return null;
    }

    public static boolean usernameExists(String username) {
        String sql = "SELECT id FROM users WHERE username = ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();
            return rs.next();

        } catch (SQLException e) {
            System.err.println("Check username failed: " + e.getMessage());
            return false;
        }
    }

    public static boolean emailExists(String email) {
        String sql = "SELECT id FROM users WHERE email = ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, email);
            ResultSet rs = pstmt.executeQuery();
            return rs.next();

        } catch (SQLException e) {
            System.err.println("Check email failed: " + e.getMessage());
            return false;
        }
    }

    public static User getUserByUsername(String username) {
        String sql = "SELECT id, username, email, role, postal_code, is_timeofuse, solar_implementation, solar_size, battery_implementation, battery_size, battery_remain FROM users WHERE username = ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return new User(
                        rs.getInt("id"),
                        rs.getString("username"),
                        rs.getString("email"),
                        rs.getString("role"),
                        rs.getString("postal_code"),
                        rs.getInt("is_timeofuse") == 1,
                        rs.getInt("solar_implementation") == 1,
                        rs.getDouble("solar_size"),
                        rs.getInt("battery_implementation") == 1,
                        rs.getDouble("battery_size"),
                        rs.getDouble("battery_remain")
                );
            }

        } catch (SQLException e) {
            System.err.println("Get user failed: " + e.getMessage());
        }

        return null;
    }

    public static String getUserEmail(String username) {
        User user = getUserByUsername(username);
        return (user != null) ? user.getEmail() : null;
    }

    public static String getUserRole(String username) {
        User user = getUserByUsername(username);
        return (user != null) ? user.getRole() : null;
    }

    public static String getUsernameByEmail(String email) {
        String sql = "SELECT username FROM users WHERE email = ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, email);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getString("username");
            }

        } catch (SQLException e) {
            System.err.println("Get username by email failed: " + e.getMessage());
        }

        return null;
    }


    public static boolean updatePassword(String username, String newPassword) {
        String sql = "UPDATE users SET password = ? WHERE username = ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, newPassword);
            pstmt.setString(2, username);
            pstmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.err.println("Update password failed: " + e.getMessage());
            return false;
        }
    }

    public static boolean updatePassword(int userId, String oldPassword, String newPassword) {
        String checkSql = "SELECT id FROM users WHERE id = ? AND password = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement check = conn.prepareStatement(checkSql)) {
            check.setInt(1, userId);
            check.setString(2, oldPassword);
            try (ResultSet rs = check.executeQuery()) {
                if (!rs.next()) {
                    return false;
                }
            }
        } catch (SQLException e) {
            System.err.println("Update password failed: " + e.getMessage());
            return false;
        }

        String sql = "UPDATE users SET password = ? WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, newPassword);
            pstmt.setInt(2, userId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Update password failed: " + e.getMessage());
            return false;
        }
    }

    public static boolean deleteAccount(String username, String password) {
        String sql = "SELECT id FROM users WHERE username = ? AND password = ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);
            pstmt.setString(2, password);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                int userId = rs.getInt("id");
                String deleteSql = "DELETE FROM users WHERE id = ?";
                PreparedStatement deleteStmt = conn.prepareStatement(deleteSql);
                deleteStmt.setInt(1, userId);
                deleteStmt.executeUpdate();
                return true;
            }

        } catch (SQLException e) {
            System.err.println("Delete account failed: " + e.getMessage());
        }

        return false;
    }

    public static boolean updateUsername(int userId, String newUsername) {
        String currentSql = "SELECT username FROM users WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement check = conn.prepareStatement(currentSql)) {
            check.setInt(1, userId);
            try (ResultSet rs = check.executeQuery()) {
                if (rs.next() && newUsername.equals(rs.getString("username"))) {
                    return true;
                }
            }
        } catch (SQLException e) {
            System.err.println("Update username failed: " + e.getMessage());
            return false;
        }

        if (usernameExists(newUsername)) {
            return false;
        }

        String sql = "UPDATE users SET username = ? WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, newUsername);
            pstmt.setInt(2, userId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Update username failed: " + e.getMessage());
            return false;
        }
    }

    public static boolean updateEmail(int userId, String newEmail) {
        String currentSql = "SELECT email FROM users WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement check = conn.prepareStatement(currentSql)) {
            check.setInt(1, userId);
            try (ResultSet rs = check.executeQuery()) {
                if (rs.next() && newEmail.equals(rs.getString("email"))) {
                    return true;
                }
            }
        } catch (SQLException e) {
            System.err.println("Update email failed: " + e.getMessage());
            return false;
        }

        if (emailExists(newEmail)) {
            return false;
        }

        String sql = "UPDATE users SET email = ? WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, newEmail);
            pstmt.setInt(2, userId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Update email failed: " + e.getMessage());
            return false;
        }
    }

    public static boolean updatePostalCode(int userId, String postalCode) {
        String sql = "UPDATE users SET postal_code = ? WHERE id = ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, postalCode);
            pstmt.setInt(2, userId);
            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Update postal code failed: " + e.getMessage());
            return false;
        }
    }

    public static boolean updateUserProfile(int userId, String username, String email, String postalCode) {
        if (!updateUsername(userId, username)) return false;
        if (!updateEmail(userId, email)) return false;
        if (!updatePostalCode(userId, postalCode)) return false;
        return true;
    }

    public static boolean updateTimeOfUse(int userId, boolean enabled) {
        String sql = "UPDATE users SET is_timeofuse = ? WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, enabled ? 1 : 0);
            pstmt.setInt(2, userId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Update time of use failed: " + e.getMessage());
            return false;
        }
    }

    public static boolean isTimeOfUse(int userId) {
        String sql = "SELECT is_timeofuse FROM users WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) return rs.getInt("is_timeofuse") == 1;
            }
        } catch (SQLException e) {
            System.err.println("Get time of use failed: " + e.getMessage());
        }
        return false;
    }

    public static boolean updateSolarImplementation(int userId, boolean enabled) {
        String sql = "UPDATE users SET solar_implementation = ? WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, enabled ? 1 : 0);
            pstmt.setInt(2, userId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Update solar implementation failed: " + e.getMessage());
            return false;
        }
    }

    public static boolean isSolarImplementation(int userId) {
        String sql = "SELECT solar_implementation FROM users WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) return rs.getInt("solar_implementation") == 1;
            }
        } catch (SQLException e) {
            System.err.println("Get solar implementation failed: " + e.getMessage());
        }
        return false;
    }

    public static boolean updateSolarSize(int userId, double size) {
        String sql = "UPDATE users SET solar_size = ? WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setDouble(1, size);
            pstmt.setInt(2, userId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Update solar size failed: " + e.getMessage());
            return false;
        }
    }

    public static double getSolarSize(int userId) {
        String sql = "SELECT solar_size FROM users WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) return rs.getDouble("solar_size");
            }
        } catch (SQLException e) {
            System.err.println("Get solar size failed: " + e.getMessage());
        }
        return 0.0;
    }

    public static boolean updateBatteryImplementation(int userId, boolean enabled) {
        String sql = "UPDATE users SET battery_implementation = ? WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, enabled ? 1 : 0);
            pstmt.setInt(2, userId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Update battery implementation failed: " + e.getMessage());
            return false;
        }
    }

    public static boolean isBatteryImplementation(int userId) {
        String sql = "SELECT battery_implementation FROM users WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) return rs.getInt("battery_implementation") == 1;
            }
        } catch (SQLException e) {
            System.err.println("Get battery implementation failed: " + e.getMessage());
        }
        return false;
    }

    public static boolean updateBatterySize(int userId, double size) {
        String sql = "UPDATE users SET battery_size = ? WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setDouble(1, size);
            pstmt.setInt(2, userId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Update battery size failed: " + e.getMessage());
            return false;
        }
    }

    public static double getBatterySize(int userId) {
        String sql = "SELECT battery_size FROM users WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) return rs.getDouble("battery_size");
            }
        } catch (SQLException e) {
            System.err.println("Get battery size failed: " + e.getMessage());
        }
        return 0.0;
    }

    public static boolean updateBatteryRemain(int userId, double remain) {
        String sql = "UPDATE users SET battery_remain = ? WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setDouble(1, remain);
            pstmt.setInt(2, userId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Update battery remain failed: " + e.getMessage());
            return false;
        }
    }

    public static double getBatteryRemain(int userId) {
        String sql = "SELECT battery_remain FROM users WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) return rs.getDouble("battery_remain");
            }
        } catch (SQLException e) {
            System.err.println("Get battery remain failed: " + e.getMessage());
        }
        return 0.0;
    }
}