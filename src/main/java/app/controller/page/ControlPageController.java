package app.controller.page;

import app.controller.component.ApplianceCardController;
import javafx.fxml.FXML;
import javafx.scene.Node;

import java.util.List;

public class ControlPageController {

    // These will inject if your controlpage.fxml has:
    // <fx:include fx:id="card1" source="appliancecard.fxml" .../>
    @FXML private Node card1;
    @FXML private ApplianceCardController card1Controller;

    @FXML private Node card2;
    @FXML private ApplianceCardController card2Controller;

    @FXML private Node card3;
    @FXML private ApplianceCardController card3Controller;

    @FXML private Node card4;
    @FXML private ApplianceCardController card4Controller;

    @FXML private Node card5;
    @FXML private ApplianceCardController card5Controller;

    @FXML private Node card6;
    @FXML private ApplianceCardController card6Controller;

    private List<Node> cardNodes;
    private List<ApplianceCardController> cardControllers;

    // UI-only dummy appliance data
    private static class ApplianceUI {
        String name, room, power;
        boolean on;
        ApplianceUI(String name, String room, String power, boolean on) {
            this.name = name;
            this.room = room;
            this.power = power;
            this.on = on;
        }
    }

    private final List<ApplianceUI> appliances = List.of(
            new ApplianceUI("Fan", "Master Bedroom", "Power Consuming: 100W (Working)", true),
            new ApplianceUI("Lights", "Master Bedroom", "Power Consuming: 500W (Working)", true),
            new ApplianceUI("Fridge", "Kitchen", "Power Consuming: 150W (Working)", false),
            new ApplianceUI("Air-Conditioner", "Living Room", "Power Consuming: 420W (Working)", true),
            new ApplianceUI("Iron", "Living Room", "Power Consuming: 10W (Idling)", false),
            new ApplianceUI("Lamp", "Outdoor", "Power Consuming: 5W (Working)", false)
    );

    @FXML
    public void initialize() {
        cardNodes = List.of(card1, card2, card3, card4, card5, card6);
        cardControllers = List.of(card1Controller, card2Controller, card3Controller,
                card4Controller, card5Controller, card6Controller);

        showFiltered("All");
    }

    // Room filters (wired from your buttons)
    @FXML
    private void onFilterAll() {
        showFiltered("All");
    }

    @FXML
    private void onFilterLivingRoom() {
        showFiltered("Living Room");
    }

    @FXML
    private void onFilterMasterBedroom() {
        showFiltered("Master Bedroom");
    }

    @FXML
    private void onAddNewSwitch() {
        System.out.println("Add New Switch clicked (UI only for now)");
    }

    private void showFiltered(String room) {
        List<ApplianceUI> filtered = room.equals("All")
                ? appliances
                : appliances.stream().filter(a -> a.room.equals(room)).toList();

        // Fill cards with filtered data, hide unused
        for (int i = 0; i < cardControllers.size(); i++) {
            if (i < filtered.size()) {
                ApplianceUI a = filtered.get(i);
                cardControllers.get(i).setData(a.name, a.room, a.power, a.on);

                cardNodes.get(i).setVisible(true);
                cardNodes.get(i).setManaged(true);
            } else {
                cardNodes.get(i).setVisible(false);
                cardNodes.get(i).setManaged(false);
            }
        }
    }
}