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
    private ComboBox<Double> systemSizeCombo;
    @FXML
    private ComboBox<Double> batteryCapacityCombo;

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
        // Current user fetching
        User currentUser = Session.getCurrentUser();

        // Time of Use setup
        boolean tou = UserDatabase.isTimeOfUse(currentUser.getId());
        touToggle.setText(tou ? "ON" : "OFF");
        touToggle.setSelected(tou);
        touToggle.selectedProperty().addListener((obs, oldVal, newVal) -> {
            touToggle.setText(newVal ? "ON" : "OFF");
            updateToggleColor(touToggle);
            UserDatabase.updateTimeOfUse(Session.getCurrentUser().getId(),  newVal);
            Session.refreshCurrentUser();
        });

        // Solar implementation button setup
        boolean isSolarImplementation = currentUser.isSolarImplementation();
        solarToggle.setSelected(isSolarImplementation);
        solarToggle.setText(isSolarImplementation ? "ON" : "OFF");
        solarToggle.selectedProperty().addListener((obs, oldVal, newVal) -> {
            UserDatabase.updateSolarImplementation(currentUser.getId(), newVal);
            solarToggle.setText(newVal ? "ON" : "OFF");
            systemSizeCombo.setDisable(!newVal);
            if (!newVal) {
                batteryToggle.setDisable(true);
                batteryCapacityCombo.setDisable(true);
            } else {
                batteryToggle.setDisable(false);
                batteryCapacityCombo.setDisable(!batteryToggle.isSelected());
            }
            updateToggleColor(solarToggle);
            Session.refreshCurrentUser();
        });

        // System size combo box button setup
        systemSizeCombo.getItems().addAll(3.0, 5.0, 6.6, 8.0, 10.0, 12.0);
        systemSizeCombo.setValue(UserDatabase.getSolarSize(currentUser.getId()));
        systemSizeCombo.setDisable(!isSolarImplementation);
        systemSizeCombo.valueProperty().addListener((obs, oldVal, newVal) -> {
            UserDatabase.updateSolarSize(currentUser.getId(), systemSizeCombo.getValue());
            Session.refreshCurrentUser();
        });

        // Battery implementation button setup
        boolean batteryImplementation = currentUser.isBatteryImplementation();
        batteryToggle.setSelected(batteryImplementation);
        batteryToggle.setText(batteryImplementation ? "ON" : "OFF");
        batteryToggle.selectedProperty().addListener((obs, oldVal, newVal) -> {
            UserDatabase.updateBatteryImplementation(currentUser.getId(), newVal);
            batteryToggle.setText(newVal ? "ON" : "OFF");
            updateToggleColor(batteryToggle);
            batteryCapacityCombo.setDisable(!newVal);
            Session.refreshCurrentUser();
        });

        // Battery size combo box button setup
        batteryCapacityCombo.getItems().addAll(5.0, 10.0, 15.0, 20.0);
        batteryCapacityCombo.setValue(UserDatabase.getBatterySize(currentUser.getId()));
        batteryCapacityCombo.setDisable(!batteryImplementation);
        batteryCapacityCombo.valueProperty().addListener((obs, oldVal, newVal) -> {
            UserDatabase.updateBatterySize(currentUser.getId(), batteryCapacityCombo.getValue());
            Session.refreshCurrentUser();
        });

        // Initialize color
        updateToggleColor(solarToggle);
        updateToggleColor(batteryToggle);
        updateToggleColor(touToggle);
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
}
