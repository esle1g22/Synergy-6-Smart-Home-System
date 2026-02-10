package app.controller.component;

import app.controller.page.SettingPageController;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Button;
import javafx.scene.Cursor;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;


public class NavigationBarController {

    private SettingPageController settingController;
    private AnchorPane settingsPane;

    @FXML
    private Button btnStatistics, btnControl, btnSolar;

    @FXML
    public void initialize() {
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
