package app.controller.page;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.input.MouseEvent;

import java.io.IOException;

public class StatisticsPageController {

    @FXML
    private AnchorPane mainPane;

    @FXML
    private ImageView backgroundImage3, backgroundImage4, backgroundImage5, backgroundImage6, backgroundImage7;

    private AnchorPane settingsPane;
    private SettingPageController settingController;

    @FXML
    public void initialize() {
        // Load images
        backgroundImage3.setImage(new Image(getClass().getResource("/images/horizontal.png").toExternalForm()));
        backgroundImage4.setImage(new Image(getClass().getResource("/images/icon1.png").toExternalForm()));
        backgroundImage5.setImage(new Image(getClass().getResource("/images/icon2.png").toExternalForm()));
        backgroundImage6.setImage(new Image(getClass().getResource("/images/icon3.png").toExternalForm()));
        backgroundImage7.setImage(new Image(getClass().getResource("/images/p2.png").toExternalForm()));

        // Load settings pane
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/settingpage.fxml"));
            settingsPane = loader.load();
            settingController = loader.getController();

            // Add to mainPane
            mainPane.getChildren().add(settingsPane);

        } catch (IOException e) {
            e.printStackTrace();
        }

        // Click image to toggle settings
        backgroundImage4.setOnMouseClicked(event -> {
            if (settingController != null) {
                settingController.toggleSettingsPane();
            }
        });

        // Click anywhere outside settings to hide it
        mainPane.addEventFilter(MouseEvent.MOUSE_PRESSED, event -> {
            if (settingController != null && settingController.isVisible()) {
                double x = event.getSceneX();
                double y = event.getSceneY();

                // Bounds of settingsPane in scene coordinates
                double paneX = settingsPane.localToScene(settingsPane.getBoundsInLocal()).getMinX();
                double paneY = settingsPane.localToScene(settingsPane.getBoundsInLocal()).getMinY();
                double paneWidth = settingsPane.getWidth();
                double paneHeight = settingsPane.getHeight();

                boolean clickedInside = x >= paneX && x <= paneX + paneWidth &&
                        y >= paneY && y <= paneY + paneHeight;

                // if clicked outside and not on the image, hide settings
                if (!clickedInside && event.getTarget() != backgroundImage4) {
                    settingController.hideSettingsPane();
                }
            }
        });
    }
}