package app.controller.page;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class AddApplianceController {

    @FXML private TextField applianceNameField;
    @FXML private ComboBox<String> applianceRoomCombo;
    @FXML private ToggleButton applianceStateToggle;
    @FXML private TextField newRoomField;
    @FXML private Button addRoomButton;
    @FXML private Button removeRoomButton;

    private final List<String> defaultRooms = List.of(
            "Living Room",
            "Master Bedroom",
            "Kitchen",
            "Bathroom",
            "Outdoor"
    );

    private final List<String> rooms = new ArrayList<>();
    private Consumer<ApplianceFormData> onSaveCallback;

    public static class ApplianceFormData {
        private final String name;
        private final String room;
        private final boolean on;
        private final List<String> updatedRooms;

        public ApplianceFormData(String name, String room, boolean on, List<String> updatedRooms) {
            this.name = name;
            this.room = room;
            this.on = on;
            this.updatedRooms = updatedRooms;
        }

        public String getName() {
            return name;
        }

        public String getRoom() {
            return room;
        }

        public boolean isOn() {
            return on;
        }

        public List<String> getUpdatedRooms() {
            return updatedRooms;
        }
    }

    @FXML
    public void initialize() {
        applianceStateToggle.setSelected(false);
        applianceStateToggle.setText("OFF");

        applianceNameField.textProperty().addListener((observable, oldValue, newValue) -> {
            int maxLength = 20;
            if (newValue.length() > maxLength) {
                applianceNameField.setText(oldValue);
            }
        });

        newRoomField.textProperty().addListener((observable, oldValue, newValue) -> {
            int maxLength = 20;
            if (newValue.length() > maxLength) {
                newRoomField.setText(oldValue);
            }
        });
    }

    public void setRooms(List<String> existingRooms) {
        rooms.clear();
        rooms.addAll(existingRooms);
        refreshRoomCombo();

        if (!rooms.isEmpty()) {
            applianceRoomCombo.setValue(rooms.get(0));
        }
    }

    public void setOnSaveCallback(Consumer<ApplianceFormData> onSaveCallback) {
        this.onSaveCallback = onSaveCallback;
    }

    private void refreshRoomCombo() {
        applianceRoomCombo.setItems(FXCollections.observableArrayList(rooms));
    }

    @FXML
    private void onTogglePopupState() {
        applianceStateToggle.setText(applianceStateToggle.isSelected() ? "ON" : "OFF");
    }

    @FXML
    private void onAddRoom() {
        String inputRoom = newRoomField.getText() == null ? "" : newRoomField.getText().trim();

        if (inputRoom.isEmpty()) {
            return;
        }

        boolean alreadyExists = rooms.stream()
                .anyMatch(room -> room.equalsIgnoreCase(inputRoom));

        if (alreadyExists) {
            applianceRoomCombo.setValue(
                    rooms.stream()
                            .filter(room -> room.equalsIgnoreCase(inputRoom))
                            .findFirst()
                            .orElse(rooms.get(0))
            );
            newRoomField.clear();
            return;
        }

        rooms.add(inputRoom);
        refreshRoomCombo();
        applianceRoomCombo.setValue(inputRoom);
        newRoomField.clear();
    }

    @FXML
    private void onRemoveRoom() {
        String selectedRoom = applianceRoomCombo.getValue();

        if (selectedRoom == null || selectedRoom.isEmpty()) {
            return;
        }

        if (defaultRooms.contains(selectedRoom)) {
            return;
        }

        rooms.removeIf(room -> room.equalsIgnoreCase(selectedRoom));
        refreshRoomCombo();

        if (!rooms.isEmpty()) {
            applianceRoomCombo.setValue(rooms.get(0));
        } else {
            applianceRoomCombo.setValue(null);
        }
    }

    @FXML
    private void onSaveAppliance() {
        String name = applianceNameField.getText() == null ? "" : applianceNameField.getText().trim();
        String room = applianceRoomCombo.getValue();
        boolean isOn = applianceStateToggle.isSelected();

        if (name.isEmpty() || room == null || room.isEmpty()) {
            return;
        }

        if (onSaveCallback != null) {
            onSaveCallback.accept(new ApplianceFormData(
                    name,
                    room,
                    isOn,
                    new ArrayList<>(rooms)
            ));
        }

        closeWindow();
    }

    @FXML
    private void onClosePopup() {
        closeWindow();
    }

    private void closeWindow() {
        Stage stage = (Stage) applianceNameField.getScene().getWindow();
        stage.close();
    }
}