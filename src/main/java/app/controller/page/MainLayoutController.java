package app.controller.page;

import app.core.Navigator;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.animation.FadeTransition;
import javafx.stage.Stage;
import javafx.util.Duration;

public class MainLayoutController {

    @FXML
    private StackPane contentPane;

    public void init() {
        try {
            FXMLLoader loader = new FXMLLoader(MainLayoutController.class.getResource("/fxml/controlpage.fxml"));
            Node page = loader.load();
            contentPane.getChildren().clear();
            contentPane.getChildren().add(page);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    public void setPage(String fxmlPage) {
        try {
            FXMLLoader loader = new FXMLLoader(MainLayoutController.class.getResource("/fxml/" + fxmlPage + ".fxml"));
            Node newPage = loader.load();

            // Add fade transition
            FadeTransition ft = new FadeTransition(Duration.millis(500), newPage);
            ft.setFromValue(0);
            ft.setToValue(1);

            contentPane.getChildren().clear();
            contentPane.getChildren().add(newPage);
            ft.play();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}