package app.controller.page;

import javafx.animation.TranslateTransition;
import javafx.fxml.FXML;
import javafx.scene.layout.AnchorPane;
import javafx.util.Duration;

public class SettingPageController {

    @FXML
    private AnchorPane settingPane; // Root pane of settingpage.fxml

    private boolean isVisible = false; // track visibility

    @FXML
    public void initialize() {
        // Initially hide above the screen
        settingPane.setTranslateY(-200); // adjust to your pane height
        settingPane.setVisible(false);
    }

    public void toggleSettingsPane() {
        if (isVisible) {
            hideSettingsPane();
        } else {
            showSettingsPane();
        }
    }

    public void showSettingsPane() {
        settingPane.setVisible(true);

        TranslateTransition tt = new TranslateTransition(Duration.millis(300), settingPane);
        tt.setFromY(-settingPane.getPrefHeight()); // slide from above
        tt.setToY(64); // below top bar
        tt.play();

        isVisible = true;
    }

    public void hideSettingsPane() {
        TranslateTransition tt = new TranslateTransition(Duration.millis(300), settingPane);
        tt.setFromY(settingPane.getTranslateY());
        tt.setToY(-settingPane.getPrefHeight());
        tt.setOnFinished(e -> settingPane.setVisible(false)); // hide after animation
        tt.play();

        isVisible = false;
    }

    public boolean isVisible() {
        return isVisible;
    }
}