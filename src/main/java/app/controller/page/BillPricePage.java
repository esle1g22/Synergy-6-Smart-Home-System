package app.controller.page;

import app.controller.component.InsertDataPopup;
import app.core.Navigator;
import app.database.TableQuery;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.paint.Color;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

import static javafx.scene.control.PopupControl.USE_COMPUTED_SIZE;

public class BillPricePage {


    @FXML
    public void initialize() {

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