package app.controller.page;

import app.controller.component.InsertDataPopup;
import app.core.Navigator;
import app.database.TableQuery;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.paint.Color;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.w3c.dom.Text;

import java.sql.Array;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static javafx.scene.control.PopupControl.USE_COMPUTED_SIZE;

public class BillPricePage {


    @FXML private TextField general1, general2, general3, general4, general5, general6, general7, general8, general9, general10;
    @FXML private TextField offPeakPrice, peakPrice;
    @FXML private ComboBox<Integer> peakHourStart, peakHourEnd;
    @FXML private Label respondLabel;
    private ObservableList<TextField> generalTariffTextField = FXCollections.observableArrayList();
    private ObservableList<TextField> timeOfUseTextField = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        // Previous general tariff setup
        generalTariffTextField.addAll(general1, general2, general3, general4, general5, general6, general7, general8, general9, general10);
        ArrayList<Double> generalTariffList = new ArrayList<>(Arrays.asList(0.001, 0.2, 0.3, 0.4, 0.5, 0.6, 0.7, 0.8, 0.9, 10.0));
        int index = 0;
        for (TextField field : generalTariffTextField) {
            field.setText(String.format("%.4f", generalTariffList.get(index)));
            index++;
        }

        // Peak hour range setup
        for (int i = 1; i <= 24; i++) {
            peakHourStart.getItems().add(i);
            peakHourEnd.getItems().add(i);
        }
        peakHourStart.setValue(14);
        peakHourEnd.setValue(22);

        // Time of use tariff setup
        timeOfUseTextField.addAll(offPeakPrice, peakPrice);
        ArrayList<Double> timeOfUseTariffList = new ArrayList<>(Arrays.asList(0.0023, 0.0051));
        index = 0;
        for (TextField field : timeOfUseTextField) {
            field.setText(String.format("%.4f", timeOfUseTariffList.get(index)));
            index++;
        }
    }

    @FXML
    private void saveUpdate() {
        // Update database
        boolean respond = true;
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