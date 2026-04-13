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
        String sql = "SELECT id, username, email, role FROM users WHERE username = ? AND password = ?";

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
                        rs.getString("role")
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
        String sql = "SELECT id, username, email, role, phone, postal_code, country FROM users WHERE username = ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                User user = new User(
                        rs.getInt("id"),
                        rs.getString("username"),
                        rs.getString("email"),
                        rs.getString("role")
                );

                user.setPhone(rs.getString("phone"));
                user.setPostalCode(rs.getString("postal_code"));
                user.setCountry(rs.getString("country"));

                return user;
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

    public static boolean updateUserProfile(int userId, String username,
                                            String email, String phone,
                                            String postalCode, String country) {
        String sql = "UPDATE users SET username = ?, email = ?, phone = ?, postal_code = ?, country = ? WHERE id = ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);
            pstmt.setString(2, email);
            pstmt.setString(3, phone);
            pstmt.setString(4, postalCode);
            pstmt.setString(5, country);
            pstmt.setInt(6, userId);

            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Update profile failed: " + e.getMessage());
            return false;
        }
    }
}
