package app.controller.component;

import app.controller.page.SettingPageController;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.Cursor;
import javafx.scene.layout.AnchorPane;

/**
 * Navigation bar always stays bottom
 * This class handles:
 * - Page switching for three main function page
 */
public class NavigationBarController {

    /** Three pages buttons */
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

}
