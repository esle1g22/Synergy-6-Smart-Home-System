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

        btnStatistics.setOnAction(event -> {
            try {
                app.core.Navigator.goTo("statisticspage", true);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });

        btnControl.setOnAction(event -> {
            try {
                app.core.Navigator.goTo("controlpage", true);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });

        btnSolar.setOnAction(event -> {
            try {
                app.core.Navigator.goTo("solarpage", true);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    public void setActive(String page) {
        // default style (light brown)
        String normal = "-fx-background-color: #cca881; -fx-font-size: 12px; -fx-background-radius: 12;";
        // active style (dark brown)
        String active = "-fx-background-color: #894e00; -fx-font-size: 12px; -fx-background-radius: 12;";

        btnStatistics.setStyle(normal);
        btnControl.setStyle(normal);
        btnSolar.setStyle(normal);

        switch (page) {
            case "statisticspage" -> btnStatistics.setStyle(active);
            case "controlpage" -> btnControl.setStyle(active);
            case "solarpage" -> btnSolar.setStyle(active);
            default -> { /* do nothing */ }
        }
    }

//    @FXML
//    public void initialize() {
//        btnStatistics.setCursor(Cursor.HAND);
//        btnControl.setCursor(Cursor.HAND);
//        btnSolar.setCursor(Cursor.HAND);
//
//        // Bottom button clicks
//        btnStatistics.setOnAction(event -> System.out.println("Statistics clicked"));
//        btnControl.setOnAction(event -> System.out.println("Control clicked"));
//        btnSolar.setOnAction(event -> System.out.println("Solar clicked"));
//    }

    public AnchorPane getSettingsPane() {
        return settingsPane;
    }

    public SettingPageController getSettingController() {
        return settingController;
    }
}
