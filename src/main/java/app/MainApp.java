package app;

import app.core.DataPollingService;
import app.util.FontLoader;
import app.core.Navigator;
import app.database.DatabaseManager;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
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

    /**
     * Called by the JavaFX runtime to start the application.
     * @param stage the primary stage provided by the JavaFX runtime
     * @throws IOException if application initialization fails
     */
    @Override
    public void start(Stage stage) throws IOException {
        FontLoader.loadFonts(); // load all fonts
        // Load first page
        Parent root = FXMLLoader.load(getClass().getResource("/fxml/loginpage.fxml"));
        DatabaseManager.initialize();
        Navigator.init(stage);
        stage.setTitle("Synergy-6");
        stage.show();
        DataPollingService.start(1,10);
    }

    /**
     * Called automatically by JavaFX when the app window is closed.
     * Ensures background threads are shut down cleanly.
     */
    @Override
    public void stop() {
        DataPollingService.shutdown();
        System.out.println("App closed cleanly.");
    }
}

