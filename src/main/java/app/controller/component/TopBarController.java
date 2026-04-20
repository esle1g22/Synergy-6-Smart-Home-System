package app.controller.component;

import app.core.Navigator;
import app.core.Session;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Objects;

public class TopBarController {

    @FXML
    private ImageView settingImage, logoImage, notificationImage;

    @FXML
    private void initialize() {
        settingImage.setImage(new Image(Objects.requireNonNull(getClass().getResource("/images/settingIcon.png")).toExternalForm()));
        logoImage.setImage(new Image(Objects.requireNonNull(getClass().getResource("/images/horizontalLogo.png")).toExternalForm()));
        notificationImage.setImage(new Image(Objects.requireNonNull(getClass().getResource("/images/notificationIcon.png")).toExternalForm()));

        // When clicking notification, open pop-up
        notificationImage.setOnMouseClicked(e -> openNotificationPopup());
    }

    public void goToSetting() throws IOException {
        Session.setLastPage(Session.getCurrentPage(), true);
        Navigator.goTo("settingpage", false);
    }

    private void openNotificationPopup() {
        try {
            // Load the FXML for pop-up
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/notificationpopup.fxml"));
            VBox pane = loader.load();
            pane.setStyle("-fx-background-color: #ffed90;");
            // Create new Stage (pop-up window)
            Stage stage = new Stage();
            stage.setTitle("Suggestion Notifications");
            stage.setScene(new Scene(pane));

            stage.initModality(Modality.APPLICATION_MODAL); // blocks main window interaction
            stage.setResizable(false);
            stage.showAndWait();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}