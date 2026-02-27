package app.controller.component;

import javafx.fxml.FXML;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.util.Objects;

public class TopBarController {

    @FXML
    private ImageView settingImage, logoImage, notificationImage, searchImage;
    @FXML
    private void initialize() {
        settingImage.setImage(new Image(Objects.requireNonNull(getClass().getResource("/images/settingimage.png")).toExternalForm()));
        logoImage.setImage(new Image(Objects.requireNonNull(getClass().getResource("/images/horizontallogo.png")).toExternalForm()));
        notificationImage.setImage(new Image(Objects.requireNonNull(getClass().getResource("/images/notificationimage.png")).toExternalForm()));
        searchImage.setImage(new Image(Objects.requireNonNull(getClass().getResource("/images/searchimage.png")).toExternalForm()));
    }
}

