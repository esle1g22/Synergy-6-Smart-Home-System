package app.controller.page;

import app.controller.component.ApplianceCardController;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.FlowPane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class ControlPageController {

    @FXML private FlowPane applianceContainer;

    @FXML private Button allButton;
    @FXML private Button livingRoomButton;
    @FXML private Button masterBedroomButton;
    @FXML private Button kitchenButton;
    @FXML private Button bathroomButton;

    private String currentRoom = "All";

    private static final String ACTIVE_BUTTON_STYLE =
            "-fx-background-color: #894e00; " +
                    "-fx-text-fill: white; " +
                    "-fx-font-size: 10px; " +
                    "-fx-background-radius: 12; " +
                    "-fx-font-weight: bold;";

    private static final String INACTIVE_BUTTON_STYLE =
            "-fx-background-color: #cca881; " +
                    "-fx-text-fill: black; " +
                    "-fx-font-size: 10px; " +
                    "-fx-background-radius: 12;";

    private final List<String> rooms = new ArrayList<>(List.of(
            "Living Room",
            "Master Bedroom",
            "Kitchen",
            "Bathroom",
            "Outdoor"
    ));

    private static class ApplianceUI {
        String name;
        String room;
        String power;
        boolean on;

        ApplianceUI(String name, String room, String power, boolean on) {
            this.name = name;
            this.room = room;
            this.power = power;
            this.on = on;
        }
    }

    private final List<ApplianceUI> appliances = new ArrayList<>(List.of(
            new ApplianceUI("Gaming Setup", "Master Bedroom", "Power Consuming : 100 Watt (Working)", true),
            new ApplianceUI("Air-Conditioner #1", "Master Bedroom", "Power Consuming : 1500 Watt (Working)", true),
            new ApplianceUI("Fridge", "Kitchen", "Power Consuming : 250 Watt (Working)", true),
            new ApplianceUI("Air-Conditioner #2", "Bathroom", "Power Consuming : 1000 Watt (Working)", true),
            new ApplianceUI("Iron", "Living Room", "Power Consuming : 10 Watt (Idling)", true),
            new ApplianceUI("Autogate Lamp", "Outdoor", "Power Consuming : 0 Watt (Idle)", false)
    ));

    @FXML
    public void initialize() {
        setActiveRoomButton("All");
        renderAppliances();
    }

    @FXML
    private void onFilterAll() {
        currentRoom = "All";
        setActiveRoomButton("All");
        renderAppliances();
    }

    @FXML
    private void onFilterLivingRoom() {
        currentRoom = "Living Room";
        setActiveRoomButton("Living Room");
        renderAppliances();
    }

    @FXML
    private void onFilterMasterBedroom() {
        currentRoom = "Master Bedroom";
        setActiveRoomButton("Master Bedroom");
        renderAppliances();
    }

    @FXML
    private void onFilterKitchen() {
        currentRoom = "Kitchen";
        setActiveRoomButton("Kitchen");
        renderAppliances();
    }

    @FXML
    private void onFilterBathroom() {
        currentRoom = "Bathroom";
        setActiveRoomButton("Bathroom");
        renderAppliances();
    }

    @FXML
    private void onAddNewSwitch() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/addappliance.fxml"));
            Scene scene = new Scene(loader.load());

            AddApplianceController controller = loader.getController();
            controller.setRooms(new ArrayList<>(rooms));
            controller.setOnSaveCallback(formData -> {
                rooms.clear();
                rooms.addAll(formData.getUpdatedRooms());

                String powerText = formData.isOn()
                        ? "Power Consuming : -- Watt (Working)"
                        : "Power Consuming : -- Watt (Idle)";

                appliances.add(new ApplianceUI(
                        formData.getName(),
                        formData.getRoom(),
                        powerText,
                        formData.isOn()
                ));

                renderAppliances();
            });

            Window owner = applianceContainer.getScene().getWindow();

            Stage stage = new Stage();
            stage.initOwner(owner);
            stage.initModality(Modality.WINDOW_MODAL);
            stage.setTitle("Add Appliance");
            stage.setScene(scene);
            stage.setResizable(false);

            double ownerWidth = owner.getWidth();
            stage.setWidth(ownerWidth);

            stage.showAndWait();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void renderAppliances() {
        applianceContainer.getChildren().clear();

        List<ApplianceUI> filtered = appliances.stream()
                .filter(a -> currentRoom.equals("All") || a.room.equals(currentRoom))
                .toList();

        for (ApplianceUI appliance : filtered) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/appliancecard.fxml"));
                Node cardNode = loader.load();

                ApplianceCardController controller = loader.getController();
                controller.setData(appliance.name, appliance.room, appliance.power, appliance.on);

                applianceContainer.getChildren().add(cardNode);

            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private void setActiveRoomButton(String selectedRoom) {
        allButton.setStyle(INACTIVE_BUTTON_STYLE);
        livingRoomButton.setStyle(INACTIVE_BUTTON_STYLE);
        masterBedroomButton.setStyle(INACTIVE_BUTTON_STYLE);
        kitchenButton.setStyle(INACTIVE_BUTTON_STYLE);
        bathroomButton.setStyle(INACTIVE_BUTTON_STYLE);

        switch (selectedRoom) {
            case "All" -> allButton.setStyle(ACTIVE_BUTTON_STYLE);
            case "Living Room" -> livingRoomButton.setStyle(ACTIVE_BUTTON_STYLE);
            case "Master Bedroom" -> masterBedroomButton.setStyle(ACTIVE_BUTTON_STYLE);
            case "Kitchen" -> kitchenButton.setStyle(ACTIVE_BUTTON_STYLE);
            case "Bathroom" -> bathroomButton.setStyle(ACTIVE_BUTTON_STYLE);
        }
    }
}