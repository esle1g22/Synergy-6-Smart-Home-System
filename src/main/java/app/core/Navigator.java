package app.core;

import app.controller.page.MainLayoutController;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.util.Optional;

// A class to navigate through all the pages
public class Navigator {

    // Stage initialize
    private static Stage stage;
    private static MainLayoutController mainController;

    // Initialize function to set initial page to mainlayout
    public static void init(Stage primaryStage) {
        try {
            // Connect the stage with primary stage
            stage = primaryStage;

            // Load the given initial layout
            FXMLLoader loader = new FXMLLoader(Navigator.class.getResource("/fxml/mainlayout.fxml"));
            Scene scene = new Scene(loader.load());
            mainController = loader.getController();
            mainController.init("welcomepage", false);
            stage.setScene(scene);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Control page switching via mainlayout
    public static void goTo(String page, Boolean includeTopBottomBar) {
        try {
            if (mainController != null) {
                mainController.setPage(page, includeTopBottomBar);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}