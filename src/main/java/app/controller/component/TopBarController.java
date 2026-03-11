package app.controller.component;

import app.core.Navigator;
import javafx.fxml.FXML;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.io.IOException;
import java.util.Objects;

public class TopBarController {

    @FXML
    private ImageView settingImage, logoImage, notificationImage, searchImage;
    @FXML
    private void initialize() {
        settingImage.setImage(new Image(Objects.requireNonNull(getClass().getResource("/images/settingIcon.png")).toExternalForm()));
        logoImage.setImage(new Image(Objects.requireNonNull(getClass().getResource("/images/horizontalLogo.png")).toExternalForm()));
        notificationImage.setImage(new Image(Objects.requireNonNull(getClass().getResource("/images/notificationIcon.png")).toExternalForm()));
        searchImage.setImage(new Image(Objects.requireNonNull(getClass().getResource("/images/searchIcon.png")).toExternalForm()));
    }

    public void goToSetting() throws IOException {
        Navigator.goTo("settingpage", false);
    }
}

