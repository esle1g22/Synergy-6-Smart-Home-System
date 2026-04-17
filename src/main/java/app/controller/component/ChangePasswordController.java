package app.controller.component;

import app.core.Navigator;
import app.core.Session;
import app.model.User;
import app.util.Formatter;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class ChangePasswordController {

    // ================= FXML FIELDS =================

    @FXML private PasswordField oldPasswordField;
    @FXML private TextField oldPasswordTextField;

    @FXML private PasswordField newPasswordField;
    @FXML private TextField newPasswordTextField;

    @FXML private PasswordField confirmPasswordField;
    @FXML private TextField confirmPasswordTextField;

    @FXML private CheckBox showPasswordCheckBox;

    @FXML private Label successLabel;
    @FXML private Label errorLabel;

    private User user;

    private boolean isDirty = false;

    // ================= INITIALIZE =================

    @FXML
    public void initialize() {
        user = Session.getCurrentUser();
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);

        // ================= FORMATTERS =================

        // No spaces allowed
        oldPasswordField.setTextFormatter(Formatter.noSpaceFormatter());
        newPasswordField.setTextFormatter(Formatter.noSpaceFormatter());
        confirmPasswordField.setTextFormatter(Formatter.noSpaceFormatter());

        oldPasswordTextField.setTextFormatter(Formatter.noSpaceFormatter());
        newPasswordTextField.setTextFormatter(Formatter.noSpaceFormatter());
        confirmPasswordTextField.setTextFormatter(Formatter.noSpaceFormatter());

        // Max length = 30
        Formatter.limitWords(oldPasswordField, 30);
        Formatter.limitWords(newPasswordField, 30);
        Formatter.limitWords(confirmPasswordField, 30);

        Formatter.limitWords(oldPasswordTextField, 30);
        Formatter.limitWords(newPasswordTextField, 30);
        Formatter.limitWords(confirmPasswordTextField, 30);

        // 🔥 detect ANY change
        changeListener(oldPasswordField);
        changeListener(newPasswordField);
        changeListener(confirmPasswordField);

        changeListener(oldPasswordTextField);
        changeListener(newPasswordTextField);
        changeListener(confirmPasswordTextField);

        // attach close handler AFTER scene ready
        Platform.runLater(this::attachCloseHandler);
    }

    private void changeListener(TextInputControl field) {
        field.textProperty().addListener((obs, oldVal, newVal) -> {
            isDirty = true;
        });
    }

    private void attachCloseHandler() {
        Stage stage = (Stage) oldPasswordField.getScene().getWindow();

        stage.setOnCloseRequest(event -> {

            if (!isDirty) {
                return;
            }

            event.consume();
            showConfirmPopup(stage);
        });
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

    // ================= SHOW / HIDE PASSWORD =================

    @FXML
    private void togglePasswordVisibility() {

        boolean show = showPasswordCheckBox.isSelected();

        sync(oldPasswordField, oldPasswordTextField, show);
        sync(newPasswordField, newPasswordTextField, show);
        sync(confirmPasswordField, confirmPasswordTextField, show);
    }

    private void sync(PasswordField pf, TextField tf, boolean show) {

        if (show) {
            tf.setText(pf.getText());
            tf.setVisible(true);
            tf.setManaged(true);

            pf.setVisible(false);
            pf.setManaged(false);
        } else {
            pf.setText(tf.getText());
            pf.setVisible(true);
            pf.setManaged(true);

            tf.setVisible(false);
            tf.setManaged(false);
        }
    }

    // ================= SAVE PASSWORD =================

    @FXML
    private void handleSavePassword() {

        String oldPass = getOldPassword();
        String newPass = getNewPassword();
        String confirmPass = getConfirmPassword();

        // 1. empty check
        if (oldPass.isEmpty() || newPass.isEmpty() || confirmPass.isEmpty()) {
            showError("All fields are required.");
            return;
        }

        // 2. check old password
        if (!oldPass.equals(user.getPassword())) {
            showError("Old password is incorrect.");
            return;
        }

        // 3. check match
        if (!newPass.equals(confirmPass)) {
            showError("New password and confirm password do not match.");
            return;
        }

        // 4. prevent same password reuse (optional but good)
        if (newPass.equals(oldPass)) {
            showError("New password cannot be same as old password.");
            return;
        }

        // 4. update password
        user.setPassword(newPass);

        isDirty = false;

        showSuccess("Password updated successfully!");

        clearFields();
    }

    // ================= HELPERS =================

    private String getOldPassword() {
        return oldPasswordField.isVisible()
                ? oldPasswordField.getText()
                : oldPasswordTextField.getText();
    }

    private String getNewPassword() {
        return newPasswordField.isVisible()
                ? newPasswordField.getText()
                : newPasswordTextField.getText();
    }

    private String getConfirmPassword() {
        return confirmPasswordField.isVisible()
                ? confirmPasswordField.getText()
                : confirmPasswordTextField.getText();
    }

    private void clearFields() {
        oldPasswordField.clear();
        oldPasswordTextField.clear();

        newPasswordField.clear();
        newPasswordTextField.clear();

        confirmPasswordField.clear();
        confirmPasswordTextField.clear();
    }

    // ================= MESSAGES =================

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