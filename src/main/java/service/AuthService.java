package service;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class AuthService {

    private Map<String, String> users = new HashMap<>();
    private Map<String, String> rememberMeTokens = new HashMap<>();
    private Map<String, String> resetTokens = new HashMap<>();

    public AuthService() {
        // Dummy user
        users.put("alex@mail.com", "password123");
    }

    // ✅ Welcome Page Logic
    public String getWelcomeMessage() {
        return "Welcome to the Application";
    }

    // ✅ Login Logic
    public boolean login(String email, String password) {
        return users.containsKey(email) && users.get(email).equals(password);
    }

    // ✅ Sign Up Logic
    public boolean register(String email, String password) {
        if (password.length() < 6) return false;
        if (users.containsKey(email)) return false;

        users.put(email, password);
        return true;
    }

    // ✅ Forget Password Logic
    public String createResetToken(String email) {
        if (!users.containsKey(email)) return null;

        String token = UUID.randomUUID().toString();
        resetTokens.put(token, email);
        return token;
    }

    public boolean validateResetToken(String token) {
        return resetTokens.containsKey(token);
    }

    // ✅ Remember Me Logic
    public String createRememberMeToken(String email) {
        if (!users.containsKey(email)) return null;

        String token = UUID.randomUUID().toString();
        rememberMeTokens.put(token, email);
        return token;
    }

    public boolean validateRememberMeToken(String token) {
        return rememberMeTokens.containsKey(token);
    }
}