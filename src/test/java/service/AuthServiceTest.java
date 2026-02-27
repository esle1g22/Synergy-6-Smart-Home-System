package service;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

public class AuthServiceTest {

    AuthService authService;

    @BeforeEach
    void setup() {
        authService = new AuthService();
    }

    // ✅ Welcome Page Test
    @Test
    void welcomeMessageTest() {
        String message = authService.getWelcomeMessage();
        assertEquals("Welcome to the Application", message);
    }

    // ✅ Login Tests
    @Test
    void loginSuccessTest() {
        assertTrue(authService.login("alex@mail.com", "password123"));
    }

    @Test
    void loginFailWrongPasswordTest() {
        assertFalse(authService.login("alex@mail.com", "wrong"));
    }

    @Test
    void loginFailUnknownUserTest() {
        assertFalse(authService.login("unknown@mail.com", "password123"));
    }

    // ✅ Sign Up Tests
    @Test
    void signupSuccessTest() {
        assertTrue(authService.register("new@mail.com", "secure123"));
    }

    @Test
    void signupFailWeakPasswordTest() {
        assertFalse(authService.register("new@mail.com", "123"));
    }

    @Test
    void signupFailDuplicateUserTest() {
        assertFalse(authService.register("alex@mail.com", "password123"));
    }

    // ✅ Forget Password Tests
    @Test
    void resetTokenCreationTest() {
        String token = authService.createResetToken("alex@mail.com");
        assertNotNull(token);
        assertTrue(authService.validateResetToken(token));
    }

    @Test
    void resetTokenFailForUnknownUserTest() {
        String token = authService.createResetToken("unknown@mail.com");
        assertNull(token);
    }

    // ✅ Remember Me Tests
    @Test
    void rememberMeTokenTest() {
        String token = authService.createRememberMeToken("alex@mail.com");
        assertNotNull(token);
        assertTrue(authService.validateRememberMeToken(token));
    }

    @Test
    void rememberMeFailForUnknownUserTest() {
        String token = authService.createRememberMeToken("unknown@mail.com");
        assertNull(token);
    }
}