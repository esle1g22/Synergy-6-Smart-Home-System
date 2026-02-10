package app.util;

import javafx.scene.control.Alert;

/**
 * Utility class for handling and show error to user via popup.
 * This class handles:
 * - Show login error popup
 * - Show blank input error
 */
public class ErrorPopup {
    /**
     * Login username and password incorrect.
     */
    public static void showLoginError() {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Login Failed");
        alert.setHeaderText("Invalid Login");
        alert.setContentText("Username or password is incorrect.");

        alert.showAndWait();
    }

    /**
     * Login username or password was blank.
     */
    public static void showLoginBlankError() {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Login Failed");
        alert.setHeaderText("Invalid Login");
        alert.setContentText("Username or password cannot be blank.");

        alert.showAndWait();
    }

    /**
     * Sign-up username, password, password confirmation, or email was blank.
     */
    public static void showSignupBlankError() {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Sign Up Failed");
        alert.setHeaderText("Invalid Sign Up");
        alert.setContentText("Username, password, password confirmation, and email cannot be blank.");

        alert.showAndWait();
    }

    /**
     * Sign-up password confirmation failed.
     */
    public static void showSignupPasswordError() {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Sign Up Failed");
        alert.setHeaderText("Invalid Sign Up");
        alert.setContentText("Confirmation password doesnt match.");

        alert.showAndWait();
    }

    /**
     * Login username and password incorrect.
     */
    public static void showSignupDuplicatedError() {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Sign Up Failed");
        alert.setHeaderText("Invalid Sign Up");
        alert.setContentText("Username or email duplicated.");

        alert.showAndWait();
    }
}
