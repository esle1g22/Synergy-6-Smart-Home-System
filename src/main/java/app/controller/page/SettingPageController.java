package app.controller.page;

import app.controller.component.DeleteAccountController;
import app.controller.component.LogOutController;
import app.core.Navigator;
import app.core.Session;
import app.database.UserDatabase;
import app.util.RememberUser;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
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
            Navigator.goTo("welcomepage", false);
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
            if (UserDatabase.deleteAccount(Session.getCurrentUser(), controller.getPasswordField())) {
                Navigator.goTo("welcomepage", false);
            }
            else {
                controller.showPasswordError();
            }
        }
    }

}