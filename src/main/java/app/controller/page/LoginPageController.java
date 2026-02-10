package app.controller.page;

import app.MainApp;
import app.core.Navigator;
import app.database.UserDatabase;
import app.model.User;
import app.util.EmailSender;
import app.util.ErrorPopup;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.w3c.dom.Text;

import javax.mail.MessagingException;
import java.io.IOException;
import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;


/**
 * Controller class for the Login Page.
 * This class handles:
 * - Initializing UI elements (logos/images)
 * - Retrieving user input from username and password fields
 * - Handling login and navigation actions
 */
public class LoginPageController {

    /** Outer decorative logo image */
    @FXML
    private ImageView outerLogoImage;

    /** Inner main logo image */
    @FXML
    private ImageView innerLogoImage;

    /** Text field for username input */
    @FXML
    private TextField usernameInput;

    /** Password field for password input */
    @FXML
    private PasswordField passwordInput;

    /**
     * Called automatically by JavaFX after the FXML is loaded.
     * Loads and sets the logo images displayed on the login page.
     */
    public void initialize() {
        Image outerLogo = new Image(Objects.requireNonNull(getClass().getResource("/images/wave.png")).toExternalForm());
        outerLogoImage.setImage(outerLogo);

        Image innerLogo = new Image(Objects.requireNonNull(getClass().getResource("/images/logo.png")).toExternalForm());
        innerLogoImage.setImage(innerLogo);
    }

    /**
     * Handles the Register button click event.
     * Navigates the user to the sign-up page.
     *
     * @throws IOException if the FXML file cannot be loaded
     */
    public void goToSignupPage() throws IOException {
        Navigator.goTo("signuppage", false);
    }

    /**
     * Handles the Login button click event and perform a login process.
     *
     * @throws IOException if the FXML file cannot be loaded
     */
    public void handleLogin() throws IOException {

        // Retrieve user input from the fields
        String username = usernameInput.getText();
        String password = passwordInput.getText();

        // Stop if empty input
        if (username.isEmpty() || password.isEmpty()) {
            ErrorPopup.showLoginBlankError();
            return;
        }

        // Attempt to log in, fail will return null
        User user = UserDatabase.login(username, password);
        if (user != null) {
            MainApp.setCurrentUser(user);
            Navigator.goTo("statisticspage", true);
        } else {
            ErrorPopup.showLoginError();
            passwordInput.clear();
            usernameInput.clear();
        }
    }

    /**
     * Allow user to recover password via receive an OTP from email.
     */
    public void forgetPassword() throws IOException{
        FXMLLoader loader = new FXMLLoader(MainLayoutController.class.getResource("/fxml/forgetpassword.fxml"));
        Stage popup = new Stage();
        popup.setTitle("Popup Window");
        Scene popupScene = new Scene(loader.load());
        popup.setScene(popupScene);
        popup.initModality(Modality.APPLICATION_MODAL);
        popup.show();
    }
}