package app.controller.component;

import app.util.Formatter;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.w3c.dom.Text;

public class DeleteAccountController {
    @FXML
    private Label messageLabel, errorLabel;

    @FXML
    private PasswordField passwordField;

    @FXML
    private TextField passwordTextField;

    @FXML
    private CheckBox showPasswordCheckBox;

    private boolean answer;

    @FXML
    private void initialize() {
        // Binding checkbox to show password field
        passwordTextField.textProperty().bindBidirectional(passwordField.textProperty());
        showPasswordCheckBox.selectedProperty().addListener((obs, wasSelected, isSelected) -> {
            if (isSelected) {
                // Show password as text
                passwordTextField.setVisible(true);
                passwordTextField.setManaged(true);
                passwordField.setVisible(false);
                passwordField.setManaged(false);
            } else {
                // Hide password
                passwordTextField.setVisible(false);
                passwordTextField.setManaged(false);
                passwordField.setVisible(true);
                passwordField.setManaged(true);
            }
        });

        // Limit to no space and maximum length
        passwordTextField.setTextFormatter(Formatter.noSpaceFormatter());
        passwordField.setTextFormatter(Formatter.noSpaceFormatter());
        Formatter.limitWords(passwordField, 30);
    }

    public boolean getAnswer() {
        return answer;
    }

    public String getPasswordField() {
        return passwordField.getText();
    }

    public void showPasswordError() {
        errorLabel.setText("Password incorrect!");
    }

    @FXML
    private void handleYes() {
        answer = true;
        close();
    }

    @FXML
    private void handleNo() {
        answer = false;
        close();
    }

    private void close() {
        Stage stage = (Stage) messageLabel.getScene().getWindow();
        stage.close();
    }
}
