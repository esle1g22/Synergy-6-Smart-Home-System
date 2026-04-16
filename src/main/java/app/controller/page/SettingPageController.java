package app.controller.page;

import app.controller.component.DeleteAccountController;
import app.controller.component.LogOutController;
import app.core.AutomationService;
import app.core.Navigator;
import app.core.Session;
import app.util.RememberUser;
import javafx.event.Event;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;

public class SettingPageController {

    @FXML
    private Label notificationLabel;


    @FXML
    private void initialize() {
        notificationLabel.setOnMouseClicked(e -> openNotificationPopup());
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
            AutomationService.shutdown();
            Navigator.goTo("welcomepage", false);
        }
    }

    public void openAccount(Event event) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/fxml/account.fxml"));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle("User Profile");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setResizable(false);
            stage.initOwner(((Node) event.getSource()).getScene().getWindow());

            stage.showAndWait();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void openSolarSetting(Event event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/solarsetting.fxml"));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle("Solar Setting");
            stage.setScene(new Scene(root));

            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setResizable(false);

            // Tie the popup to the current window
            stage.initOwner(((Node) event.getSource()).getScene().getWindow());

            stage.show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Method that will be called by FXML
    public void openTerms(Event event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/terms.fxml"));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle("Terms & Conditions");
            stage.setScene(new Scene(root));

            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setResizable(false);

            // Tie the popup to the current window
            stage.initOwner(((Node) event.getSource()).getScene().getWindow());

            stage.show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void openPrivacy(Event event) {
        try {
            // Load the privacy FXML
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/privacy.fxml"));
            Parent root = loader.load();

            // Create a new Stage (popup window)
            Stage stage = new Stage();
            stage.setTitle("Privacy Policy");
            stage.setScene(new Scene(root));

            // Make it modal so the main window is blocked while open
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setResizable(false);

            // Tie the popup to the current window
            stage.initOwner(((Node) event.getSource()).getScene().getWindow());

            // Show the popup
            stage.show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void openNotificationPopup() {
        try {
            // Load the FXML for pop-up
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/notificationpopup.fxml"));
            AnchorPane pane = loader.load();
            pane.setStyle("-fx-background-color: #ffed90;");
            // Create new Stage (pop-up window)
            Stage stage = new Stage();
            stage.setTitle("Today's Notifications");
            stage.setScene(new Scene(pane));

            stage.initModality(Modality.APPLICATION_MODAL); // blocks main window interaction
            stage.setResizable(false);
            stage.showAndWait();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void openFeedback(Event event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/feedback.fxml"));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle("Feedback");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setResizable(false);
            stage.initOwner(((Node) event.getSource()).getScene().getWindow());
            stage.show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void openAboutUs(Event event) {
        try {
            // Load the About Us FXML
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/aboutus.fxml"));
            Parent root = loader.load();

            // Create a new Stage (popup window)
            Stage stage = new Stage();
            stage.setTitle("About Us");
            stage.setScene(new Scene(root));

            // Make it modal so the main window is blocked while open
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setResizable(false);

            // Tie the popup to the current window
            stage.initOwner(((Node) event.getSource()).getScene().getWindow());

            // Show the popup
            stage.show();

        } catch (Exception e) {
            e.printStackTrace();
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
            AutomationService.shutdown();
            Navigator.goTo("welcomepage", false);
        }
    }

    @FXML private void openAdminPanel() {
        try {
            Navigator.goTo("adminpage", false);
        } catch  (IOException e) {
            System.err.println("Failed to open admin panel: " + e.getMessage());
        }
    }

}