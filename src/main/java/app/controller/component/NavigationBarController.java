package app.controller.component;

import app.controller.page.SettingPageController;
import app.core.Navigator;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.Cursor;
import javafx.scene.layout.AnchorPane;

import java.io.IOException;

/**
 * Navigation bar always stays bottom
 * This class handles:
 * - Page switching for three main function page
 */
public class NavigationBarController {

    /** Three pages buttons */
    @FXML
    private Button statisticsButton, controlButton, solarButton;

    @FXML
    public void initialize() {
        statisticsButton.setCursor(Cursor.HAND);
        controlButton.setCursor(Cursor.HAND);
        solarButton.setCursor(Cursor.HAND);
        setActive(statisticsButton);
    }

    public void goToStatisticsPage() throws IOException {
        Navigator.goTo("statisticspage", true);
        setActive(statisticsButton);
    }

    public void goToControlPage() throws IOException {
        Navigator.goTo("controlpage", true);
        setActive(controlButton);
    }

    public void goToSolarPage() throws IOException {
        Navigator.goTo("solarpage", true);
        setActive(solarButton);
    }


    public void setActive(Button selectedButton) {
        // Inactive = Light brown && Active = Dark brown
        String inactive = "-fx-background-color: #cca881; -fx-font-size: 12px; -fx-background-radius: 12;";
        String active = "-fx-background-color: #894e00; -fx-font-size: 12px; -fx-background-radius: 12;";

        statisticsButton.setStyle(inactive);
        controlButton.setStyle(inactive);
        solarButton.setStyle(inactive);
        selectedButton.setStyle(active);
    }
}
