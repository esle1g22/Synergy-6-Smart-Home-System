package app.controller.component;

import javafx.fxml.FXML;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;

import java.util.Objects;

public class TopBarController {

    @FXML
    private ImageView backgroundImage3, backgroundImage4, backgroundImage5, backgroundImage6;
    @FXML
    private void initialize() {
        backgroundImage3.setImage(new Image(Objects.requireNonNull(getClass().getResource("/images/horizontal.png")).toExternalForm()));
        backgroundImage4.setImage(new Image(Objects.requireNonNull(getClass().getResource("/images/icon1.png")).toExternalForm()));
        backgroundImage5.setImage(new Image(Objects.requireNonNull(getClass().getResource("/images/icon2.png")).toExternalForm()));
        backgroundImage6.setImage(new Image(Objects.requireNonNull(getClass().getResource("/images/icon3.png")).toExternalForm()));
    }
}

