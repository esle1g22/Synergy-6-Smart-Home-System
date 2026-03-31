package app.controller.component;

import app.database.UserDatabase;
import app.util.EmailSender;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import javax.mail.MessagingException;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Controller for the "Forget Password" feature.
 * This class handles:
 * - OTP sending after email validation
 * - Verify OTP to change password
 */
public class ForgetPasswordController {

    /** Parents stage control */
    public Stage stage;

    /** Local save details to double confirm */
    public String emailKeyIn, currentOTP;

    @FXML
    private Label errorLabel, respondLabel;

    /** Email, OTP input text field */
    @FXML
    private TextField emailField, OTPField;

    /** New password input password field */
    @FXML
    private PasswordField newPasswordField;

    /**
     * Setter method to be able to control the stage.
     * @param stage from the parent to control
     */
    public void setStage(Stage stage) {
        this.stage = stage;
    }

    /**
     * Generates a 6-digit OTP and sends it to the user's email.
     * If the email does not exist in the database, the method exits.
     */
    public void sendOTP() {
        // Email existing verification
        String username = UserDatabase.getUsernameByEmail(emailField.getText());

        // OTP generation
        String randomOTP = String.format("%06d", ThreadLocalRandom.current().nextInt(0, 1_000_000));
        currentOTP = randomOTP;
        emailKeyIn = emailField.getText();

        // OTP sent message, but stop if email wrong
        errorLabel.setText("");
        respondLabel.setText("OTP sent successfully");
        if (username == null) {
            return;
        }

        // Email sending
        try {
            EmailSender.sendEmail(emailField.getText(), "Change your password on SYnergy-6", randomOTP);
        } catch (MessagingException ex) {
            throw new RuntimeException(ex);
        }
    }

    /**
     * Verifies the OTP entered by the user.
     * If both the OTP and email match, the user's password is updated.
     */
    public void verifyOTP() {
        if (OTPField.getText().equals(currentOTP) && emailField.getText().equals(emailKeyIn)) {
            UserDatabase.updatePassword(UserDatabase.getUsernameByEmail(emailKeyIn) , newPasswordField.getText());
            stage.close();
        }
        else {
            respondLabel.setText("");
            errorLabel.setText("Incorrect OTP");
        }
    }
}
