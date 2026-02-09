package app;

import app.core.Navigator;
import javafx.application.Application;
import javafx.stage.Stage;
import java.io.IOException;


/**
 * Entry point for the Synergy-6 JavaFX application.
 * Responsible for initializing the primary stage.
 */
public class MainApp extends Application {

    /**
     * Called by the JavaFX runtime to start the application.
     *
     * @param stage the primary stage provided by the JavaFX runtime
     * @throws IOException if application initialization fails
     */
    @Override
    public void start(Stage stage) throws IOException {
        Navigator.init(stage);
        stage.setTitle("Synergy-6");
        stage.show();
    }

    /**
     * Launches the JavaFX application.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {
        launch(args);
    }
}

