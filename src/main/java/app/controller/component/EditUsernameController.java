package app.controller.component;

import app.core.Session;
import app.database.UserDatabase;
import app.model.User;
import app.util.Formatter;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;

public class EditUsernameController {

    @FXML private TextField usernameField;
    @FXML private Label successLabel;
    @FXML private Label errorLabel;

    private AccountController accountController;
    private User user;

    private String originalUsername;
    private boolean isDirty = false;

    public void setAccountController(AccountController accountController) {
        this.accountController = accountController;
    }

    @FXML
    public void initialize() {
        user = Session.getCurrentUser();

        errorLabel.setVisible(false);
        errorLabel.setManaged(false);

        // 1. set original FIRST (IMPORTANT)
        originalUsername = user.getUsername();

        // 2. set field ONCE
        usernameField.setText(originalUsername);

        // apply constraints
        usernameField.setTextFormatter(Formatter.noSpaceFormatter());
        Formatter.limitWords(usernameField, 30);

        // detect changes
        usernameField.textProperty().addListener((obs, oldVal, newVal) -> {
            String username = normalize(newVal);
            isDirty = !username.equals(normalize(originalUsername));

            if (username.isEmpty()) {
                showError("Username cannot be empty!");
                return;
            }

            if (username.length() < 3) {
                showError("Username must be at least 3 characters!");
                return;
            }

            if (username.length() > 30) {
                showError("Username cannot exceed 30 characters!");
                return;
            }

            // ✅ Skip duplicate check if same as original
            if (username.equals(normalize(originalUsername))) {
                clearMessages();
                return;
            }

            // 🔥 Real-time DB check
            if (UserDatabase.usernameExists(username)) {
                showError("Username already exists!");
            } else {
                clearMessages(); // or showSuccess("Username available!")
            }
        });

        if (user != null) {
            usernameField.setText(user.getUsername());
        }

        // IMPORTANT: wait for stage
        Platform.runLater(this::attachCloseHandler);
    }

    private void attachCloseHandler() {
        Stage stage = (Stage) usernameField.getScene().getWindow();

        stage.setOnCloseRequest(event -> {

            if (!isDirty) {
                return; // no changes → close normally
            }

            event.consume(); // stop closing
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

    @FXML
    private void handleSave() {
        String newUsername = usernameField.getText();

        if (newUsername == null || newUsername.trim().isEmpty()) {
            showError("Username cannot be empty!");
            return;
        }

        if (newUsername.length() < 3) {
            showError("Username must be at least 3 characters!");
            return;
        }

        if (newUsername.length() > 30) {
            showError("Username cannot exceed 30 characters!");
            return;
        }

        if (newUsername.equals(normalize(originalUsername))) {
            showError("No changes made.");
            return;
        }

        boolean success = UserDatabase.updateUsername(user.getId(), newUsername);
        if (!success) {
            showError("Username already exists.");
            return;
        }

        Session.refreshCurrentUser();

        if (accountController != null) {
            accountController.updateUsername(newUsername);
        }

        originalUsername = Session.getCurrentUser().getUsername();
        isDirty = false;

        showSuccess();
    }

    private String normalize(String s) {
        return s == null ? "" : s.trim();
    }

    private void showSuccess() {
        successLabel.setText("Username updated!");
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