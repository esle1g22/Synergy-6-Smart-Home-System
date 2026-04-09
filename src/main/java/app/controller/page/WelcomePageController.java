package app.controller.page;

import app.core.DataPollingService;
import app.core.Navigator;
import app.core.Session;
import app.database.UserDatabase;
import app.model.User;
import app.util.RememberUser;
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
        Image image = new Image(Objects.requireNonNull(getClass().getResource("/images/welcomeBackground.jpg")).toExternalForm());
        backgroundImage.setImage(image);
    }

    /**
     * Handle the button to proceed to login page
     * Attempt to find any remembered user details saved, if yes then directly login
     * @throws IOException if the FXML file cannot be loaded
     */
    public void switchLoginPage() throws IOException {
        // Retrieve remembered user login details
        String[] savedUserDetails = RememberUser.getRememberedUser();
        if (savedUserDetails != null) {
            User user = UserDatabase.login(savedUserDetails[0], savedUserDetails[1]);
            if (user != null) {
                Session.setCurrentUser(user);
                Navigator.goTo("statisticspage", true);
                DataPollingService.start(user.getId());
                return;
            }
        }
        Navigator.goTo("loginpage", false);
    }
}
