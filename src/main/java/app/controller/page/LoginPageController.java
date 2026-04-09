package app.controller.page;

import app.controller.component.ForgetPasswordController;
import app.core.DataPollingService;
import app.core.Navigator;
import app.core.Session;
import app.database.UserDatabase;
import app.model.User;
import app.util.Formatter;
import app.util.RememberUser;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.Modality;
import javafx.stage.Stage;
import java.io.IOException;
import java.util.Objects;


/**
 * Controller class for the Login Page.
 * This class handles:
 * - Initializing UI elements (logos/images)
 * - Retrieving user input from username and password fields
 * - Handling login and navigation actions
 */
public class LoginPageController {

    /** Outer decorative and inner logo image */
    @FXML
    private ImageView outerLogoImage, innerLogoImage;

    /** Text field for username input & shown password */
    @FXML
    private TextField usernameField, passwordTextField;

    /** Password field for password input */
    @FXML
    private PasswordField passwordField;

    /** Checkbox for show password & remember login details */
    @FXML
    private CheckBox showPasswordCheckBox, rememberCheckBox;

    /** Label for showing error */
    @FXML
    private Label errorLabel;

    /**
     * Called automatically by JavaFX after the FXML is loaded.
     * Loads and sets the logo images displayed on the login page.
     * Also bind the checkbox with the password field to show text.
     */
    public void initialize() {

        // Logo image initialize
        Image outerLogo = new Image(Objects.requireNonNull(getClass().getResource("/images/outerLogo.png")).toExternalForm());
        outerLogoImage.setImage(outerLogo);
        Image innerLogo = new Image(Objects.requireNonNull(getClass().getResource("/images/innerLogo.png")).toExternalForm());
        innerLogoImage.setImage(innerLogo);

        // Binding checkbox to show password field
        passwordTextField.textProperty().bindBidirectional(passwordField.textProperty());
        showPasswordCheckBox.selectedProperty().addListener((obs, wasSelected, isSelected) -> {
            if (isSelected) {
                // Show password as text
                passwordTextField.setVisible(true);
                passwordTextField.setManaged(true);
                passwordField.setVisible(false);
                passwordField.setManaged(false);
            } else {
                // Hide password
                passwordTextField.setVisible(false);
                passwordTextField.setManaged(false);
                passwordField.setVisible(true);
                passwordField.setManaged(true);
            }
        });

        // Input formatting - No space
        usernameField.setTextFormatter(Formatter.noSpaceFormatter());
        passwordTextField.setTextFormatter(Formatter.noSpaceFormatter());
        passwordField.setTextFormatter(Formatter.noSpaceFormatter());

        // Input formatting - Maximum length
        int maximumLength = 30;
        Formatter.limitWords(usernameField, maximumLength);
        Formatter.limitWords(passwordField, maximumLength);
        Formatter.limitWords(passwordTextField, maximumLength);
    }

    /**
     * Handles the Register button click event.
     * Navigates the user to the sign-up page.
     * @throws IOException if the FXML file cannot be loaded
     */
    public void goToSignupPage() throws IOException {
        Navigator.goTo("signuppage", false);
    }

    /**
     * Handles the Login button click event and perform a login process.
     * @throws IOException if the FXML file cannot be loaded
     */
    public void handleLogin() throws IOException {

        // Retrieve user input from the fields
        String username = usernameField.getText();
        String password = passwordField.getText();

        // Stop if empty input
        if (username.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Username or password cannot be blank.");
            return;
        }

        // Attempt to log in, fail will return null
        User user = UserDatabase.login(username, password);
        if (user != null) {
            // Check does user require to remember login
            if (rememberCheckBox.isSelected()) {
                RememberUser.saveRememberedUser(username, password);
            }
            Session.setCurrentUser(user);
            DataPollingService.start(user.getId());
            Navigator.goTo("statisticspage", true);
        } else {
            errorLabel.setText("Username or password incorrect.");
        }
    }

    /**
     * Allow user to recover password via receive an OTP from email.
     * @throws IOException if the FXML file cannot be found or loaded
     */
    public void forgetPassword() throws IOException{
        FXMLLoader loader = new FXMLLoader(MainLayoutController.class.getResource("/fxml/forgetpassword.fxml"));
        Stage popup = new Stage();
        popup.setResizable(false);
        popup.setTitle("Verification");
        Scene popupScene = new Scene(loader.load());
        popup.setScene(popupScene);
        popup.initModality(Modality.APPLICATION_MODAL);
        popup.show();

        // Allow popup to close via method
        ForgetPasswordController forgetPasswordController = loader.getController();
        forgetPasswordController.setStage(popup);
    }
}