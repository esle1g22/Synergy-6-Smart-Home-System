package app.controller.page;

import app.controller.component.DeleteAccountDialogController;
import app.controller.component.LogoutDialogController;
import app.core.Navigator;
import app.core.Session;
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
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/ConfirmLogOut.fxml"));
        Parent root = loader.load();

        LogoutDialogController controller = loader.getController();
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
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/ConfirmDeleteAccount.fxml"));
        Parent root = loader.load();

        DeleteAccountDialogController controller = loader.getController();
        Stage stage = new Stage();
        stage.setScene(new Scene(root));
        stage.setTitle("Account Deletion Confirmation");
        stage.showAndWait();

        boolean result = controller.getAnswer();
        if (result) {
            /* PLACEHOLDER - database remove user function */
            Navigator.goTo("welcomepage", false);
        }
    }

}