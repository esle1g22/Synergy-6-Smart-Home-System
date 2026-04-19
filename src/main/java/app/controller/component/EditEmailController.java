package app.controller.component;

import app.core.Session;
import app.database.UserDatabase;
import app.model.User;
import app.util.EmailSender;
import app.util.Formatter;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.application.Platform;
import javafx.stage.WindowEvent;

public class EditEmailController {

    @FXML private TextField emailField;
    @FXML private TextField otp1;
    @FXML private TextField otp2;
    @FXML private TextField otp3;
    @FXML private TextField otp4;
    @FXML private TextField otp5;
    @FXML private TextField otp6;
    @FXML private Label successLabel;
    @FXML private Label errorLabel;
    @FXML private Label sendEmailLabel;

    private AccountController accountController;
    private User user;
    private String generatedOtp;
    private String originalEmail;
    private boolean isDirty = false;

    /**
     * Injects the AccountController from the parent popup.
     */
    public void setAccountController(AccountController accountController) {
        this.accountController = accountController;
    }

    @FXML
    public void initialize() {
        user = Session.getCurrentUser();
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);

        // Disable OTP fields initially
        setOtpFieldsDisabled(true);

        // store original email
        originalEmail = user.getEmail();

        emailField.setText(originalEmail);

        // Apply input restrictions
        Formatter.limitWords(otp1, 1);
        Formatter.limitWords(otp2, 1);
        Formatter.limitWords(otp3, 1);
        Formatter.limitWords(otp4, 1);
        Formatter.limitWords(otp5, 1);
        Formatter.limitWords(otp6, 1);

        Formatter.onlyInteger(otp1);
        Formatter.onlyInteger(otp2);
        Formatter.onlyInteger(otp3);
        Formatter.onlyInteger(otp4);
        Formatter.onlyInteger(otp5);
        Formatter.onlyInteger(otp6);

        emailField.setTextFormatter(Formatter.emailFormatter());

        // Connect OTP fields for auto navigation
        setupField(otp1, otp2, null);
        setupField(otp2, otp3, otp1);
        setupField(otp3, otp4, otp2);
        setupField(otp4, otp5, otp3);
        setupField(otp5, otp6, otp4);
        setupField(otp6, null, otp5);

        if (user != null) {
            emailField.setText(user.getEmail());
        }

        // detect changes properly
        emailField.textProperty().addListener((obs, oldValue, newVal) -> {
            String email = normalize(newVal);
            isDirty = !email.equals(normalize(originalEmail));

            if (email.isEmpty()) {
                showError("Email cannot be empty");
                return;
            }

            if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
                showError("Invalid email format");
                return;
            }

            // ✅ skip if same as original
            if (email.equals(normalize(originalEmail))) {
                clearMessages();
                return;
            }
            clearMessages(); // only UI check here
        });

        // 🔥 IMPORTANT: attach AFTER scene is ready
        Platform.runLater(this::attachCloseHandler);

    }

    private void markDirty() {
        isDirty = true;
    }

    private void attachCloseHandler() {
        Stage stage = (Stage) emailField.getScene().getWindow();

        stage.setOnCloseRequest(event -> {

            if (!isDirty) {
                return; // allow close
            }

            // if changed → block closing
            event.consume();

            showConfirmPopup(stage);
        });
    }

    private String normalize(String s) {
        return s == null ? "" : s.trim();
    }

    private void showConfirmPopup(Stage owner) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/fxml/alertwindow.fxml")
            );

            Parent root = loader.load();

            Stage popup = new Stage();
            popup.setScene(new Scene(root));

            AlertWindowController controller = loader.getController();
            controller.setOwnerStage(owner);
            controller.setSelfStage(popup);

            popup.setTitle("Unsaved Changes");
            popup.initOwner(owner);
            popup.initModality(Modality.APPLICATION_MODAL);

            popup.show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Handles sending the OTP to the user's email.
     */
    @FXML
    private void handleSendOtp() {
        String email = emailField.getText();

        if (email == null || email.isEmpty()) {
            showError("Email cannot be empty.");
            return;
        }

        if (normalize(email).equals(normalize(originalEmail))) {
            showError("This is already your current email.");
            return;
        }

        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            showError("Invalid email format.");
            return;
        }

        if (UserDatabase.emailExists(email)) {
            showError("Email already exists!");
            return;
        }

        // Generate OTP
        generatedOtp = String.format("%06d",
                java.util.concurrent.ThreadLocalRandom.current().nextInt(0, 1_000_000));

        try {
            // SEND EMAIL (real OTP sending)
            EmailSender.sendEmail(
                    email,
                    "Email Verification OTP",
                    "Your OTP is: " + generatedOtp
            );

            // Enable OTP fields and focus the first one
            setOtpFieldsDisabled(false);
            clearOtpFields();
            otp1.requestFocus();

            showSuccess("OTP sent to your email.");
        } catch (Exception e) {
            showError("Failed to send email. Please try again.");
            e.printStackTrace();
        }
    }

    /**
     * Verifies the entered OTP and updates the email.
     */
    @FXML
    private void handleVerify() {
        if (generatedOtp == null) {
            showError("Please request an OTP first.");
            return;
        }

        String enteredOtp = getEnteredOtp();

        if (enteredOtp.length() != 6) {
            showError("Please enter the complete 6-digit OTP.");
            return;
        }

        if (!enteredOtp.equals(generatedOtp)) {
            showError("Invalid OTP. Please try again.");
            return;
        }

        String newEmail = emailField.getText();

        boolean success = UserDatabase.updateEmail(user.getId(), newEmail);

        if (!success) {
            showError("Email already exists or update failed!");
            return;
        }

        Session.refreshCurrentUser();

        if (accountController != null) {
            accountController.updateEmail(newEmail);
        }

        generatedOtp = null;
        setOtpFieldsDisabled(true);
        clearOtpFields();

        originalEmail = newEmail; // reset baseline
        isDirty = false;

        showSuccess("Email updated successfully!");
    }

    // ================= Helper Methods =================

    private void setOtpFieldsDisabled(boolean disabled) {
        otp1.setDisable(disabled);
        otp2.setDisable(disabled);
        otp3.setDisable(disabled);
        otp4.setDisable(disabled);
        otp5.setDisable(disabled);
        otp6.setDisable(disabled);
    }

    private void clearOtpFields() {
        otp1.clear();
        otp2.clear();
        otp3.clear();
        otp4.clear();
        otp5.clear();
        otp6.clear();
    }

    private String getEnteredOtp() {
        return otp1.getText() + otp2.getText() + otp3.getText()
                + otp4.getText() + otp5.getText() + otp6.getText();
    }

    /**
     * Handles auto-navigation between OTP fields.
     */
    private void setupField(TextField current, TextField next, TextField previous) {
        current.textProperty().addListener((obs, oldValue, newValue) -> {
            isDirty = true;
            if (newValue.length() == 1 && next != null) {
                next.requestFocus();
            }
        });

        // Move to previous field on backspace
        current.setOnKeyPressed(event -> {
            switch (event.getCode()) {
                case BACK_SPACE:
                    if (current.getText().isEmpty() && previous != null) {
                        previous.requestFocus();
                    }
                    break;
                default:
                    break;
            }
        });
    }

    private void showSuccess(String msg) {
        successLabel.setText(msg);
        successLabel.setVisible(true);
        successLabel.setManaged(true);

        errorLabel.setVisible(false);
        errorLabel.setManaged(false);
    }

    private void showError(String msg) {
        errorLabel.setText(msg);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);

        successLabel.setVisible(false);
        successLabel.setManaged(false);
    }

    private void clearMessages() {
        successLabel.setVisible(false);
        successLabel.setManaged(false);
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);
    }
}