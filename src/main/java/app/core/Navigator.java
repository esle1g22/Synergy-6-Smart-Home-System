package app.core;

import app.controller.page.MainLayoutController;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;


/**
 * Navigator handles page navigation in the application.
 * This class handles:
 * - Initializes the main layout.
 * - Provides static methods to switch between pages.
 */
public class Navigator {

    /** The primary stage of the application */
    public static Stage stage;
    /** Controller for the main layout to manage page content */
    private static MainLayoutController mainController;


    /**
     * Initializes the navigator by loading the main layout FXML.
     * Setting up the primary stage.
     * @param primaryStage The primary stage provided by JavaFX.
     * @throws IOException The FXML file cannot be found or loaded.
     */
    public static void init(Stage primaryStage) throws IOException {
        // Connect the internal stage reference with the primary stage
        stage = primaryStage;
        stage.setResizable(false); // Fixed window size

        // Load the main layout and get its controller
        FXMLLoader loader = new FXMLLoader(Navigator.class.getResource("/fxml/mainlayout.fxml"));
        Scene scene = new Scene(loader.load(), 350, 700);
        scene.getStylesheets().add(Navigator.class.getResource("/css/app.css").toExternalForm());
        mainController = loader.getController();
        mainController.init(); // Initialize main layout content

        // Set the scene to the stage
        stage.setScene(scene);
    }

    /**
     * Switches the displayed page via the main layout controller.
     * @param page The name of the FXML page to load (without extension).
     * @param includeTopBottomBar Whether the top and navigation bars should be visible.
     * @throws IOException The FXML file cannot be found or loaded.
     */
    public static void goTo(String page, Boolean includeTopBottomBar) throws IOException {
        if (mainController != null) {

            Session.setCurrentPage(page); // ✅ TRACK CURRENT PAGE

            mainController.setPage(page, includeTopBottomBar);
        }
    }
}