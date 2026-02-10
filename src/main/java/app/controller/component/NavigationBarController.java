package app.controller.component;

import app.controller.page.SettingPageController;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Button;
import javafx.scene.Cursor;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;

import java.io.IOException;

public class NavigationBarController {

    @FXML
    private ImageView backgroundImage3, backgroundImage4, backgroundImage5, backgroundImage6;

    private SettingPageController settingController;
    private AnchorPane settingsPane;

    @FXML
    private Button btnStatistics, btnControl, btnSolar;

    @FXML
    public void initialize() {

        backgroundImage3.setImage(new Image(getClass().getResource("/images/horizontal.png").toExternalForm()));
        backgroundImage4.setImage(new Image(getClass().getResource("/images/icon1.png").toExternalForm()));
        backgroundImage5.setImage(new Image(getClass().getResource("/images/icon2.png").toExternalForm()));
        backgroundImage6.setImage(new Image(getClass().getResource("/images/icon3.png").toExternalForm()));

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/fxml/settingpage.fxml")
            );
            settingsPane = loader.load();
            settingController = loader.getController();

        } catch (IOException e) {
            e.printStackTrace();
        }

        backgroundImage4.setOnMouseClicked(e -> {
            if (settingController != null) {
                settingController.toggleSettingsPane();
            }
        });

        // Set hand cursor for interactive elements
        backgroundImage4.setCursor(Cursor.HAND);
        backgroundImage5.setCursor(Cursor.HAND);
        backgroundImage6.setCursor(Cursor.HAND);

        btnStatistics.setCursor(Cursor.HAND);
        btnControl.setCursor(Cursor.HAND);
        btnSolar.setCursor(Cursor.HAND);

        // Bottom button clicks
        btnStatistics.setOnAction(event -> System.out.println("Statistics clicked"));
        btnControl.setOnAction(event -> System.out.println("Control clicked"));
        btnSolar.setOnAction(event -> System.out.println("Solar clicked"));
    }

    public AnchorPane getSettingsPane() {
        return settingsPane;
    }

    public SettingPageController getSettingController() {
        return settingController;
    }
}
