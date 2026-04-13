package app.controller.component;

import app.core.Session;
import app.database.UserDatabase;
import app.model.User;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.util.function.UnaryOperator;

public class AccountController {

    @FXML private TextField fullNameField;
    @FXML private TextField emailField;
    @FXML private TextField phoneField;
    @FXML private TextField postalCodeField;
    @FXML private TextField countryField;

    @FXML private Label errorLabel;
    @FXML private Label successLabel;
    @FXML private Button saveButton;

    private User currentUser;

    @FXML
    public void initialize() {
        errorLabel.setVisible(false);
        successLabel.setVisible(false);

        // Load current user data
        currentUser = Session.getCurrentUser();
        if (currentUser != null) {
            fullNameField.setText(currentUser.getUsername());
            emailField.setText(currentUser.getEmail());
            phoneField.setText(currentUser.getPhone());
            postalCodeField.setText(currentUser.getPostalCode());
            countryField.setText(currentUser.getCountry());
        }


        setupPostalCodeFormatter();
        setupPhoneFormatter();
        setupCountryFormatter();

        phoneField.textProperty().addListener((obs, oldVal, newVal) -> {
            String digits = newVal.replaceAll("\\D", "");

            if (digits.length() > 11) {
                digits = digits.substring(0, 11);
            }

            String formatted = formatPhone(digits);

            if (!newVal.equals(formatted)) {
                phoneField.setText(formatted);
                phoneField.positionCaret(formatted.length());
            }
        });
    }

    /**
     * Restrict postal code to 4–5 digits only.
     */
    private void setupPostalCodeFormatter() {
        UnaryOperator<TextFormatter.Change> filter = change -> {
            String newText = change.getControlNewText();
            if (newText.matches("\\d{0,5}")) {
                return change;
            }
            return null;
        };
        postalCodeField.setTextFormatter(new TextFormatter<>(filter));
    }

    /**
     * Restrict phone number to digits and format as XXX-XXXXXXX or XXX-XXXXXXXX.
     */
    private void setupPhoneFormatter() {
        UnaryOperator<TextFormatter.Change> filter = change -> {
            String newText = change.getControlNewText();

            // allow only digits
            if (!newText.matches("\\d*")) {
                return null;
            }

            // max 11 digits
            if (newText.length() > 11) {
                return null;
            }

            return change;
        };

        phoneField.setTextFormatter(new TextFormatter<>(filter));
    }

    private String formatPhone(String digits) {
        if (digits == null) return "";

        if (digits.length() <= 3) return digits;

        return digits.substring(0, 3) + "-" + digits.substring(3);
    }

    private void setupCountryFormatter() {
        UnaryOperator<TextFormatter.Change> filter = change -> {
            String newText = change.getControlNewText();

            // letters + space only
            if (!newText.matches("[a-zA-Z ]*")) {
                return null;
            }

            // max length
            if (newText.length() > 30) {
                return null;
            }

            return change;
        };

        countryField.setTextFormatter(new TextFormatter<>(filter));
    }

    /**
     * Handle Save button action.
     */
    @FXML
    private void handleSave() {
        errorLabel.setVisible(false);
        successLabel.setVisible(false);

        String name = fullNameField.getText() != null ? fullNameField.getText().trim() : "";
        String email = emailField.getText() != null ? emailField.getText().trim() : "";
        String phone = phoneField.getText() != null ? phoneField.getText().trim() : "";
        String postalCode = postalCodeField.getText() != null ? postalCodeField.getText().trim() : "";
        String country = countryField.getText() != null ? countryField.getText().trim() : "";

        // Validate required fields
        if (name.isEmpty() || email.isEmpty() || phone.isEmpty() ||
                postalCode.isEmpty() || country.isEmpty()) {
            showError("All fields are required.");
            return;
        }

        // Email validation
        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            showError("Invalid email format.");
            return;
        }

        String digitsOnly = phone.replaceAll("\\D", "");

        if (digitsOnly.length() < 10 || digitsOnly.length() > 11) {
            showError("Phone must be 10 or 11 digits.");
            return;
        }

        // Postal code validation
        if (!postalCode.matches("\\d{4,5}")) {
            showError("Postal code must be 4 or 5 digits (1000–99999).");
            return;
        }

        try {
            boolean updated = UserDatabase.updateUserProfile(
                    currentUser.getId(),
                    name,
                    email,
                    phone,
                    postalCode,
                    country
            );

            if (updated) {
                // Update session user
                currentUser.setUsername(name);
                currentUser.setEmail(email);
                currentUser.setPhone(phone);
                currentUser.setPostalCode(postalCode);
                currentUser.setCountry(country);
                Session.setCurrentUser(currentUser);

                // FORCE UI refresh (important)
                fullNameField.setText(name);
                emailField.setText(email);
                phoneField.setText(phone);
                postalCodeField.setText(postalCode);
                countryField.setText(country);

                successLabel.setText("Profile updated successfully!");
                successLabel.setVisible(true);
            } else {
                showError("Failed to update profile.");
            }
        } catch (Exception e) {
            showError("Database error: " + e.getMessage());
        }

        if (!country.matches("[a-zA-Z ]{2,30}")) {
            showError("Country must contain only letters (2–30 characters).");
            return;
        }
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
    }

    @FXML
    private void handleCancel() {
        closeWindow();
    }

    private void closeWindow() {
        Stage stage = (Stage) saveButton.getScene().getWindow();
        stage.close();
    }
}