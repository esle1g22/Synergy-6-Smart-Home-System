package app.controller.component;

import app.core.Session;
import app.database.UserDatabase;
import app.model.User;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class EditPostalController {

    @FXML private TextField postalField;
    @FXML private Label successLabel;
    @FXML private Label errorLabel;

    private AccountController accountController;
    private User user;

    private String originalPostal;
    private boolean isDirty = false;

    public void setAccountController(AccountController accountController) {
        this.accountController = accountController;
    }

    @FXML
    public void initialize() {
        user = Session.getCurrentUser();
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);

        // store original FIRST
        originalPostal = user.getPostalCode();

        postalField.setText(originalPostal);

        // Allow only digits and limit to 5 characters
        postalField.setTextFormatter(new TextFormatter<>(change -> {
            String newText = change.getControlNewText();
            if (newText.matches("\\d{0,5}")) {
                return change;
            }
            return null;
        }));

        // detect changes
        postalField.textProperty().addListener((obs, oldVal, newVal) -> {
            isDirty = !normalize(newVal).equals(normalize(originalPostal));
        });

        if (user != null) {
            postalField.setText(user.getPostalCode());
        }

        // attach close handler AFTER scene ready
        Platform.runLater(this::attachCloseHandler);
    }

    private void attachCloseHandler() {

        Stage stage = (Stage) postalField.getScene().getWindow();

        stage.setOnCloseRequest(event -> {

            if (!isDirty) {
                return; // no change → close normally
            }

            event.consume(); // block close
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
        String postal = postalField.getText();

        if (postal == null || !postal.matches("^(0[1-9]\\d{3}|[1-9]\\d{4})$")) {
            showError("Postal code must be between 01000 and 99999!");
            return;
        }

        boolean success = UserDatabase.updatePostalCode(user.getId(), postal);

        if (!success) {
            showError("Failed to update postal code!");
            return;
        }

        Session.refreshCurrentUser();

        if (accountController != null) {
            accountController.updatePostal(postal);
        }

        originalPostal = postal;
        isDirty = false;

        showSuccess("Postal code updated!");
    }

    private String normalize(String s) {
        return s == null ? "" : s.trim();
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