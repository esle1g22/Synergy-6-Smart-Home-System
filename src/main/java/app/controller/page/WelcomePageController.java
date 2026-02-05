package app.controller.page;

import javafx.fxml.FXML;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

public class WelcomePageController {
    @FXML
    private ImageView backgroundImage;

    @FXML
    public void initialize() {
        Image image = new Image(getClass().getResource("/images/p1.jpg").toExternalForm());
        backgroundImage.setImage(image);
    }
}
