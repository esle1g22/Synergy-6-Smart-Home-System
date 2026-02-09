package app.controller.page;

import app.core.Navigator;
import javafx.fxml.FXML;
import javafx.event.ActionEvent;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

public class WelcomePageController {
    // fxml component
    @FXML
    private ImageView backgroundImage;

    // Picture insert function  (fxml insertion failed)
    @FXML
    public void initialize() {
        Image image = new Image(getClass().getResource("/images/p1.jpg").toExternalForm());
        backgroundImage.setImage(image);
    }

    // Button function to login page
    @FXML
    public void switchLoginPage(ActionEvent event) {
        try {
            Navigator.goTo("loginpage", false);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
