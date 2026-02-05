package app.controller.page;

import app.controller.component.NavigationBarController;
import app.controller.component.TopBarController;
import app.core.Navigator;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.animation.FadeTransition;
import javafx.stage.Stage;
import javafx.util.Duration;

public class MainLayoutController {

    @FXML
    private StackPane contentPane;
    @FXML
    private HBox topBar;
    @FXML
    private HBox navigationBar;

    public void init(String pageName, Boolean includeTopBottomBar) {
        try {
            FXMLLoader loader = new FXMLLoader(MainLayoutController.class.getResource("/fxml/" + pageName + ".fxml"));
            Node pageNode = loader.load();
            topBottomBarRefresh(false);
            contentPane.getChildren().clear();
            contentPane.getChildren().add(pageNode);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void setPage(String fxmlPage, Boolean includeTopBottomBar) {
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

    public void topBottomBarRefresh(Boolean includeTopBottomBar) {
        FadeTransition ft1 = new FadeTransition(Duration.millis(500), topBar);
        FadeTransition ft2 = new FadeTransition(Duration.millis(500), navigationBar);
        if (includeTopBottomBar) {
            ft1.setFromValue(0);
            ft1.setToValue(1);
            ft1.play();
            ft2.setFromValue(0);
            ft2.setToValue(1);
            ft2.play();
            topBar.setMouseTransparent(true);
            navigationBar.setMouseTransparent(true);
        } else {
            ft1.setFromValue(1);
            ft1.setToValue(0);
            ft1.play();
            ft2.setFromValue(1);
            ft2.setToValue(0);
            ft2.play();
            topBar.setMouseTransparent(false);
            navigationBar.setMouseTransparent(false);
        }
    }
}