package app;

import app.core.Navigator;
import app.database.DatabaseManager;
import app.model.User;
import javafx.application.Application;
import javafx.stage.Stage;
import java.io.IOException;


/**
 * Entry point for the Synergy-6 JavaFX application.
 * This class handles:
 * - Initializing the primary stage
 * - Setter for current user details
 * - Getter to have current user details
 */
public class MainApp extends Application {

    /** Static variable for current user details */
    public static User currentUser;

    /**
     * Called by the JavaFX runtime to start the application.
     *
     * @param stage the primary stage provided by the JavaFX runtime
     * @throws IOException if application initialization fails
     */
    @Override
    public void start(Stage stage) throws IOException {
        DatabaseManager.initialize();
        Navigator.init(stage);
        stage.setTitle("Synergy-6");
        stage.show();
    }

    /**
     * Setter function for user details
     */
    public static void setCurrentUser(User user) {
        currentUser = user;
    }

    /**
     *Getter method for user details
     */
    public static User getCurrentUser() {
        return currentUser;
    }

}

