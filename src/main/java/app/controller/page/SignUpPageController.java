package app.controller.page;

import app.core.Navigator;
import app.core.Session;
import app.database.UserDatabase;
import app.model.User;
import app.util.EmailSender;
import app.util.Formatter;
import app.util.RememberUser;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import javax.mail.MessagingException;
import java.io.IOException;
import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;


/**
 * Controller class for the Sign-Up Page.
 * This class handles:
 * - Initializing UI elements (logos/images)
 * - Retrieving user input for sign-up uses and login if sign-up successful
 * - Navigation to login page
 */
public class SignUpPageController {

    /** Outer decorative and inner logo image */
    @FXML private ImageView outerLogoImage, innerLogoImage;
    /** Text field for username and email input */
    @FXML private TextField usernameField, emailField, otpField, passwordTextField, confirmPasswordTextField;
    /** Password field for password input & password confirmation */
    @FXML private PasswordField passwordField, confirmPasswordField;
    /** Checkbox for show password & remember login function*/
    @FXML private CheckBox showPasswordCheckBox, rememberCheckBox;
    /** Label for send otp & showing error */
    @FXML private Label sendOtpLabel, errorLabel;
    /** Current OTP & Email key-in **/
    private String currentOTP, emailKeyIn;

    /**
     * Called automatically by JavaFX after the FXML is loaded.
     * Loads and sets the logo images displayed on the login page.
     */
    @FXML
    public void initialize() {

        // Application logo image initialize
        Image outerLogo = new Image(Objects.requireNonNull(getClass().getResource("/images/outerLogo.png")).toExternalForm());
        outerLogoImage.setImage(outerLogo);
        Image innerLogo = new Image(Objects.requireNonNull(getClass().getResource("/images/innerLogo.png")).toExternalForm());
        innerLogoImage.setImage(innerLogo);

        // Binding checkbox to show password field
        passwordTextField.textProperty().bindBidirectional(passwordField.textProperty());
        confirmPasswordTextField.textProperty().bindBidirectional(confirmPasswordField.textProperty());
        showPasswordCheckBox.selectedProperty().addListener((obs, wasSelected, isSelected) -> {
            if (isSelected) {
                // Show password as text
                passwordTextField.setVisible(true);
                passwordTextField.setManaged(true);
                passwordField.setVisible(false);
                passwordField.setManaged(false);
                confirmPasswordTextField.setVisible(true);
                confirmPasswordTextField.setManaged(true);
                confirmPasswordField.setVisible(false);
                confirmPasswordField.setManaged(false);
            } else {
                // Hide password
                passwordTextField.setVisible(false);
                passwordTextField.setManaged(false);
                passwordField.setVisible(true);
                passwordField.setManaged(true);
                confirmPasswordTextField.setVisible(false);
                confirmPasswordTextField.setManaged(false);
                confirmPasswordField.setVisible(true);
                confirmPasswordField.setManaged(true);
            }
        });

        // Input formatting - No space
        usernameField.setTextFormatter(Formatter.noSpaceFormatter());
        emailField.setTextFormatter(Formatter.noSpaceFormatter());
        otpField.setTextFormatter(Formatter.noSpaceFormatter());
        passwordField.setTextFormatter(Formatter.noSpaceFormatter());
        passwordTextField.setTextFormatter(Formatter.noSpaceFormatter());
        confirmPasswordField.setTextFormatter(Formatter.noSpaceFormatter());
        confirmPasswordTextField.setTextFormatter(Formatter.noSpaceFormatter());

        // Input formatting - Maximum length
        Formatter.limitWords(usernameField, 30);
        Formatter.limitWords(emailField, 30);
        Formatter.limitWords(otpField, 6);
        Formatter.limitWords(passwordField, 30);
        Formatter.limitWords(passwordTextField, 30);
        Formatter.limitWords(confirmPasswordField, 30);
        Formatter.limitWords(confirmPasswordTextField, 30);
    }

    /**
     * Handles the sign-up button click event and perform a sign-up process.
     * @throws IOException if the FXML file cannot be loaded
     */
    public void handleSignUp() throws IOException {

        // Retrieve user input from the fields
        String username = usernameField.getText();
        String password = passwordField.getText();
        String otp = otpField.getText();
        String confirmPassword = confirmPasswordField.getText();
        String email = emailField.getText();

        // Check empty input
        if (username.isEmpty() || password.isEmpty() || otp.isEmpty() || confirmPassword.isEmpty() || email.isEmpty()) {
            errorLabel.setText("All information must not be blank.");
            return;
        }

        // OTP checking
        if (!otp.equals(currentOTP)) {
            errorLabel.setText("Incorrect OTP!");
            return;
        }

        // Password confirmation
        if (!password.equals(confirmPassword)) {
            errorLabel.setText("Passwords does not match.");
            confirmPasswordField.clear();
            return;
        }

        // Attempt to log in, fail will return null
        User user = UserDatabase.register(username, email, password);
        if (user != null) {
            // Check does user require to remember login
            if (rememberCheckBox.isSelected()) {
                RememberUser.saveRememberedUser(username, password);
            }
            Session.setCurrentUser(user);
            Navigator.goTo("statisticspage", true);
        } else {
            errorLabel.setText("Username or email exists.");
        }
    }

    /**
     * Navigates the user to the sign-up page.
     * @throws IOException if the FXML file cannot be loaded
     */
    public void goToLoginPage() throws IOException {
        Navigator.goTo("loginpage", false);
    }

    /**
     * Generates a 6-digit OTP and sends it to the user's email.
     * If the email field is empty, then stops.
     */
    public void sendOTP() {
        // Check empty email
        if (emailField.getText().isEmpty()) {
            errorLabel.setText("Invalid email address!");
        }

        // OTP generation
        String randomOTP = String.format("%06d", ThreadLocalRandom.current().nextInt(0, 1_000_000));
        currentOTP = randomOTP;
        emailKeyIn = emailField.getText();

        // Email sending
        try {
            EmailSender.sendEmail(emailField.getText(), "New account verification.", randomOTP);
            errorLabel.setText("");
            errorLabel.setText("OTP sent successfully.");
        } catch (MessagingException e) {
            errorLabel.setText("Invalid email address!");
            throw new RuntimeException(e);
        }
    }
}
