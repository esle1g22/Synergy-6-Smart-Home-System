package app.controller.component;

import app.database.UserDatabase;
import app.util.EmailSender;
import app.util.Formatter;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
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
    /** Error & Respond label **/
    @FXML private Label errorLabel, respondLabel;
    /** Email, OTP input text field */
    @FXML private TextField emailField, otp1, otp2, otp3, otp4, otp5, otp6, newPasswordTextField;
    /** New password input password field */
    @FXML private PasswordField newPasswordField;
    /** Showing password checkbox **/
    @FXML private CheckBox showPasswordCheckBox;


    /**
     * Initialize method.
     * To format the otp boxes limited into maximum length 1.
     */
    @FXML private void initialize() {
        newPasswordField.textProperty().bindBidirectional(newPasswordTextField.textProperty());
        showPasswordCheckBox.selectedProperty().addListener((obs, wasSelected, isSelected) -> {
            if (isSelected) {
                // Show password as text
                newPasswordField.setVisible(false);
                newPasswordField.setManaged(false);
                newPasswordTextField.setVisible(true);
                newPasswordTextField.setManaged(true);
            } else {
                // Hide password
                newPasswordField.setVisible(true);
                newPasswordField.setManaged(true);
                newPasswordTextField.setVisible(false);
                newPasswordTextField.setManaged(false);
            }
        });

        // Word limits to 1 only
        Formatter.limitWords(otp1, 1);
        Formatter.limitWords(otp2, 1);
        Formatter.limitWords(otp3, 1);
        Formatter.limitWords(otp4, 1);
        Formatter.limitWords(otp5, 1);
        Formatter.limitWords(otp6, 1);

        // Only integer allowed
        Formatter.onlyInteger(otp1);
        Formatter.onlyInteger(otp2);
        Formatter.onlyInteger(otp3);
        Formatter.onlyInteger(otp4);
        Formatter.onlyInteger(otp5);
        Formatter.onlyInteger(otp6);

        // Connection between all otp field
        setupField(otp1, otp2, null);
        setupField(otp2, otp3, otp1);
        setupField(otp3, otp4, otp2);
        setupField(otp4, otp5, otp3);
        setupField(otp5, otp6, otp4);
        setupField(otp6, null, otp5);
    }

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
        String allOtp = otp1.getText() + otp2.getText() + otp3.getText()
                + otp4.getText() + otp5.getText() + otp6.getText();
        if (allOtp.equals(currentOTP) && emailField.getText().equals(emailKeyIn)) {
            UserDatabase.updatePassword(UserDatabase.getUsernameByEmail(emailKeyIn) , newPasswordField.getText());
            stage.close();
        }
        else {
            respondLabel.setText("");
            errorLabel.setText("Incorrect OTP");
        }
    }


    private void setupField(TextField current, TextField next, TextField previous) {
        current.textProperty().addListener((obs, oldVal, newVal) -> {

            // Limit to 1 character
            if (newVal.length() > 1) {
                current.setText(newVal.substring(0, 1));
            }

            // Move forward
            if (newVal.length() == 1 && next != null) {
                next.requestFocus();
            }

            // Move backward when deleted
            if (newVal.isEmpty() && previous != null) {
                previous.requestFocus();
            }
        });
    }
}
