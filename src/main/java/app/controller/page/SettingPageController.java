package app.controller.page;

import app.controller.component.DeleteAccountController;
import app.controller.component.LogOutController;
import app.core.DataPollingService;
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
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;

public class SettingPageController {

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
            DataPollingService.shutdown();
            Navigator.goTo("welcomepage", false);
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
            DataPollingService.shutdown();
            Navigator.goTo("welcomepage", false);
        }
    }

}