package app.controller.page;

import app.controller.component.DeleteAccountController;
import app.controller.component.LogOutController;
import app.core.Navigator;
import app.core.Session;
import app.database.UserDatabase;
import app.util.RememberUser;
import javafx.event.Event;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Objects;

public class SettingPageController {

    @FXML private Label adminPanelLabel;

    @FXML
    private void initialize() {
        if (Session.getCurrentUser().getRole().equals("admin")) {
            adminPanelLabel.setVisible(true);
            adminPanelLabel.setManaged(true);
        }
    }

    @FXML
    private void handleBackLabel() throws IOException {
            Navigator.goTo(Session.getLastPage(), Session.getIncludeTopBottomBar());
    }

    public void logOut() throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/logout.fxml"));
        Parent root = loader.load();

        LogOutController controller = loader.getController();
        Stage stage = new Stage();
        stage.setScene(new Scene(root));
        stage.setTitle("Logout Confirmation");
        stage.showAndWait();

        boolean result = controller.getAnswer();
        if (result) {
            Session.removeCurrentUser();
            RememberUser.removeRememberedUser();
            Navigator.goTo("welcomepage", false);
        }
    }

    public void openAccount(Event event) {
        try {
            Navigator.goTo("account", false);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void openSolarSetting(Event event) {
        try {
            Navigator.goTo("solarsetting", false);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Method that will be called by FXML
    public void openTerms(Event event) {
        try {
            Navigator.goTo("terms", false);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void openPrivacy(Event event) {
        try {
            Navigator.goTo("privacy", false);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void openFeedback(Event event) {
        try {
            Navigator.goTo("feedback", false);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void openAboutUs(Event event) {
        try {
            Navigator.goTo("aboutus", false);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void openAdminPanel() {
        try {
            Navigator.goTo("adminpage", false);
        } catch (Exception e) {
            System.err.println("Page loading failed: " + e.getMessage());
        }
    }

    public void deleteAccount() throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/deleteaccount.fxml"));
        Parent root = loader.load();

        DeleteAccountController controller = loader.getController();
        Stage stage = new Stage();
        stage.setScene(new Scene(root));
        stage.setTitle("Account Deletion Confirmation");
        stage.showAndWait();

        if (controller.getAnswer()) {
                RememberUser.removeRememberedUser();
                Navigator.goTo("welcomepage", false);
        }
    }

    public void backToSettingPage() {
        try {
            Navigator.goTo("settingpage", false);
        } catch (Exception e) {
            System.err.println("Page loading failed: " + e.getMessage());
        }
    }

}