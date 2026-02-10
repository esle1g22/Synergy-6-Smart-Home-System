package app.controller.page;

import app.core.Navigator;
import javafx.fxml.FXML;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import java.io.IOException;
import java.util.Objects;

/**
 * Controller class for the Welcome Page.
 * This class handles:
 * - Initializing UI elements (logos/images)
 * - Navigation to login page
 */
public class WelcomePageController {

    /** Background picture's component */
    @FXML
    private ImageView backgroundImage;

    /**
     * Called automatically by JavaFX after the FXML is loaded.
     * Loads and sets the background picture.
     */
    @FXML
    public void initialize() {
        Image image = new Image(Objects.requireNonNull(getClass().getResource("/images/p1.jpg")).toExternalForm());
        backgroundImage.setImage(image);
    }

    /**
     * Handle the button to proceed to login page
     *
     * @throws IOException if the FXML file cannot be loaded
     */
    @FXML
    public void switchLoginPage() throws IOException {
        Navigator.goTo("loginpage", false);
    }
}
