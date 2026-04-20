package app.controller.component;

import app.core.Navigator;
import app.core.Session;
import app.database.UserDatabase;
import app.model.User;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ToggleButton;
import javafx.scene.input.MouseEvent;

import java.io.IOException;

public class SolarSettingController {

    @FXML
    private ToggleButton solarToggle;
    @FXML
    private ToggleButton batteryToggle;
    @FXML
    private ToggleButton touToggle;
    @FXML
    private ComboBox<String> systemSizeCombo;
    @FXML
    private ComboBox<String> batteryCapacityCombo;

    @FXML
    private void backToSettingPage(MouseEvent event) {
        try {
            Navigator.goTo("settingpage", false);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void initialize() {
        User currentUser = Session.getCurrentUser();
        boolean tou = UserDatabase.isTimeOfUse(currentUser.getId());

        // fill values safely
        systemSizeCombo.getItems().addAll("4","5","10","12");
        batteryCapacityCombo.getItems().addAll("5","10","15","20");

        // default state
        solarToggle.setSelected(true);
        batteryToggle.setSelected(true);
        touToggle.setSelected(tou);


        solarToggle.setText("ON");
        batteryToggle.setText("ON");
        touToggle.setText(tou ? "ON" : "OFF");

        // initial disable state
        systemSizeCombo.setDisable(false);
        batteryCapacityCombo.setDisable(false);

        // apply initial colors
        updateToggleColor(solarToggle);
        updateToggleColor(batteryToggle);
        updateToggleColor(touToggle);

        // Solar toggle
        solarToggle.selectedProperty().addListener((obs, oldVal, newVal) -> {
            solarToggle.setText(newVal ? "ON" : "OFF");
            systemSizeCombo.setDisable(!newVal);
            // if solar OFF → force battery disabled
            if (!newVal) {
                batteryToggle.setDisable(true);
                batteryCapacityCombo.setDisable(true);
            }
            else {
                // restore battery state properly when solar turns ON

                batteryToggle.setDisable(false);

                batteryCapacityCombo.setDisable(!batteryToggle.isSelected());
            }
            updateToggleColor(solarToggle);
        });

        // Battery toggle
        batteryToggle.selectedProperty().addListener((obs, oldVal, newVal) -> {
            batteryToggle.setText(newVal ? "ON" : "OFF");
            updateToggleColor(batteryToggle);
            batteryCapacityCombo.setDisable(!newVal);
        });

        touToggle.selectedProperty().addListener((obs, oldVal, newVal) -> {
            touToggle.setText(newVal ? "ON" : "OFF");
            updateToggleColor(touToggle);
            UserDatabase.updateTimeOfUse(Session.getCurrentUser().getId(),  newVal);
        });
    }
    private void updateToggleColor(ToggleButton toggle) {
        if (toggle.isSelected()) {
            // ON → GREEN
            toggle.setStyle(
                    "-fx-background-color: #4CAF50;" +
                            "-fx-text-fill: white;" +
                            "-fx-background-radius: 20;" +
                            "-fx-padding: 5 15;"
            );
        } else {
            // OFF → RED
            toggle.setStyle(
                    "-fx-background-color: #e74c3c;" +
                            "-fx-text-fill: white;" +
                            "-fx-background-radius: 20;" +
                            "-fx-padding: 5 15;"
            );
        }
    }

    @FXML private void updateTOU() {

    }
}
