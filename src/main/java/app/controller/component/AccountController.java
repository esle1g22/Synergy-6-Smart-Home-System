package app.controller.component;

import app.core.Navigator;
import app.core.Session;
import app.database.UserDatabase;
import app.model.User;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;

public class AccountController {

    @FXML private Label usernameLabel;
    @FXML private Label emailLabel;
    @FXML private Label postalCodeLabel;

    private User currentUser;

    @FXML
    public void initialize() {
        currentUser = Session.getCurrentUser();

        if (currentUser != null) {
            refreshUserData();
        }
    }

    private void refreshUserData() {
        usernameLabel.setText(currentUser.getUsername());
        emailLabel.setText(currentUser.getEmail());
        postalCodeLabel.setText(currentUser.getPostalCode());
    }

    @FXML
    private void handleAboutUsBack() {
        try {
            Navigator.goTo("settingpage", false);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleEditUsername() throws IOException {
        loadPopup("/fxml/username.fxml", "Edit Username");
    }

    @FXML
    private void handleEditEmail() throws IOException {
        loadPopup("/fxml/email.fxml", "Edit Email");
    }

    @FXML
    private void handleEditPostal() throws IOException {
        loadPopup("/fxml/postalcode.fxml", "Edit Postal");
    }


    @FXML
    private void handleChangePassword() throws IOException {
        loadPopup("/fxml/changepassword.fxml", "Change Password");
    }

    /**
     * Loads a popup and injects this AccountController into the popup controller
     * so it can update the UI after a successful edit.
     */
    private void loadPopup(String fxml, String title) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource(fxml));
        Parent root = loader.load();

        Object controller = loader.getController();

        // Inject this controller into popup controllers
        if (controller instanceof EditUsernameController) {
            ((EditUsernameController) controller).setAccountController(this);
        } else if (controller instanceof EditEmailController) {
            ((EditEmailController) controller).setAccountController(this);
        } else if (controller instanceof EditPostalController) {
            ((EditPostalController) controller).setAccountController(this);
        }

        Stage stage = new Stage();
        stage.setScene(new Scene(root));
        stage.setTitle(title);
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.showAndWait(); // Wait until popup closes before continuing
    }

    // === Callback methods used by popup controllers ===

    public boolean updateUsername(String username) {
        boolean success = UserDatabase.updateUsername(currentUser.getId(), username);

        if (success) {
            currentUser.setUsername(username);
            usernameLabel.setText(username);
        }

        return success;
    }

    public boolean updateEmail(String newEmail) {
        boolean success = UserDatabase.updateEmail(currentUser.getId(), newEmail);

        if (success) {
            currentUser.setEmail(newEmail);
            emailLabel.setText(newEmail);
        }

        return success;
    }

    public boolean updatePostal(String postal) {
        boolean success = UserDatabase.updatePostalCode(currentUser.getId(), postal);

        if (success) {
            currentUser.setPostalCode(postal);
            postalCodeLabel.setText(postal);
        }

        return success;
    }

    public void backToSettingPage() {
        try {
            Navigator.goTo("settingpage", true);
        } catch (IOException e) {
            System.err.println("Page loading failed: " + e.getMessage());
        }
    }
}