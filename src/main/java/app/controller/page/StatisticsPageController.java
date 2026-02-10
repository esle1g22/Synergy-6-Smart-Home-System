package app.controller.page;

import app.controller.component.NavigationBarController;
import javafx.fxml.FXML;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;

public class StatisticsPageController {

    @FXML
    private AnchorPane mainPane;

    @FXML
    private AnchorPane settingsContainer;

    @FXML
    private AnchorPane navigationBar;

    @FXML
    private NavigationBarController navBarController;

    @FXML
    public void initialize() {

        // Attach settings pane into container
        AnchorPane settingsPane = navBarController.getSettingsPane();
        settingsContainer.getChildren().add(settingsPane);

        // Click outside settings → hide
        mainPane.addEventFilter(MouseEvent.MOUSE_PRESSED, event -> {

            if (navBarController.getSettingController().isVisible()) {

                double x = event.getSceneX();
                double y = event.getSceneY();

                double paneX = settingsPane.localToScene(settingsPane.getBoundsInLocal()).getMinX();
                double paneY = settingsPane.localToScene(settingsPane.getBoundsInLocal()).getMinY();

                boolean inside =
                        x >= paneX && x <= paneX + settingsPane.getWidth() &&
                                y >= paneY && y <= paneY + settingsPane.getHeight();

                if (!inside) {
                    navBarController.getSettingController().hideSettingsPane();
                }
            }
        });
    }
}
