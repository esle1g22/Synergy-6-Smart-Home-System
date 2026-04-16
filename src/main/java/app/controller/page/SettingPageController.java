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
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Objects;

public class SettingPageController {

    @FXML
    private Label notificationLabel;


    @FXML
    private void handleBackLabel(MouseEvent event) {
        try {
            String page = Session.getLastPage();

            if (page == null) {
                Navigator.goTo("welcomepage", false);
            } else {
                Navigator.goTo(page, Session.getIncludeTopBottomBar());
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleAboutUsBack(MouseEvent event) {
        try {
            Navigator.goTo("settingpage", false);
        } catch (IOException e) {
            e.printStackTrace();
        }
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

    @FXML
    private void openAccount(MouseEvent event) {
        try {
            Navigator.goTo("account", false);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void openSolarSetting(MouseEvent event) {
        try {
            Navigator.goTo("solarsetting", false);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void openTerms(MouseEvent event) {
        try {
            Navigator.goTo("terms", false);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void openPrivacy(MouseEvent event) {
        try {
            Navigator.goTo("privacy", false);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    @FXML
    private void openFeedback(MouseEvent event) {
        try {
            Navigator.goTo("feedback", false);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void openAboutUs(MouseEvent event) {
        try {
            Navigator.goTo("aboutus", false);
        } catch (IOException e) {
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
                Navigator.goTo("welcomepage", false);
        }
    }

}