package app.controller.page;

import app.core.Navigator;
import app.core.Session;
import app.database.BillPriceDatabase;
import app.util.Formatter;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import java.util.ArrayList;
import java.util.List;

public class BillPricePageController {


    @FXML private TextField general1, general2, general3, general4, general5, general6, general7, general8, general9, general10;
    @FXML private TextField offPeakPrice, peakPrice;
    @FXML private ComboBox<Integer> peakHourStart, peakHourEnd;
    @FXML private Label respondLabel;
    private final ObservableList<TextField> generalTariffTextField = FXCollections.observableArrayList();
    private final ObservableList<TextField> timeOfUseTextField = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        // Previous general tariff setup
        generalTariffTextField.addAll(general1, general2, general3, general4, general5, general6, general7, general8, general9, general10);
        List<Double> generalTariffList = BillPriceDatabase.getGeneralTariff();
        int index = 0;
        for (TextField field : generalTariffTextField) {
            field.setText(String.format("%.4f", generalTariffList.get(index)));
            Formatter.setDouble4DecimalFormat(field);
            index++;
        }

        // Peak hour range setup
        for (int i = 1; i <= 24; i++) {
            peakHourStart.getItems().add(i);
            peakHourEnd.getItems().add(i);
        }
        peakHourStart.setValue(BillPriceDatabase.getPeakHourStart());
        peakHourEnd.setValue(BillPriceDatabase.getPeakHourEnd());

        // Time of use tariff setup
        timeOfUseTextField.addAll(offPeakPrice, peakPrice);
        List<Double> timeOfUseTariffList = BillPriceDatabase.getTouTariff();
        index = 0;
        for (TextField field : timeOfUseTextField) {
            field.setText(String.format("%.4f", timeOfUseTariffList.get(index)));
            Formatter.setDouble4DecimalFormat(field);
            index++;
        }
    }

    @FXML
    private void saveUpdate() {
        List<Double> priceList = new ArrayList<>();
        for (TextField field : generalTariffTextField) priceList.add(Formatter.parseDoubleSafe(field.getText()));
        for (TextField field : timeOfUseTextField) priceList.add(Formatter.parseDoubleSafe(field.getText()));
        boolean respond = BillPriceDatabase.updateAllPrices(priceList);
        respondLabel.setVisible(true);
        if (respond) {
            respondLabel.setText("Price updated successfully.");
            respondLabel.setStyle("-fx-text-fill: green");
        } else {
            respondLabel.setText("Price update failed.");
            respondLabel.setStyle("-fx-text-fill: red");
        }
    }


    @FXML
    private void backToSetting() {
        try {
            Navigator.goTo("settingpage", false);
        } catch (Exception e) {
            System.err.println("Failed to back to setting page: " + e.getMessage());
        }
    }

}