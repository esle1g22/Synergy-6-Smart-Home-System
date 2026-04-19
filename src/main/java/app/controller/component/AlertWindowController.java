package app.controller.component;

import javafx.fxml.FXML;
import javafx.stage.Stage;

public class AlertWindowController {

    private Stage ownerStage;   // EditEmail window
    private Stage alertStage;   // this alert window

    public void setOwnerStage(Stage ownerStage) {
        this.ownerStage = ownerStage;
    }

    public void setAlertStage(Stage alertStage) {
        this.alertStage = alertStage;
    }

    public void setSelfStage(Stage stage) {
        this.alertStage = stage;
    }

    // YES → close BOTH windows
    @FXML
    private void handleYes() {
        if (alertStage != null) alertStage.close();   // close popup
        if (ownerStage != null) ownerStage.close();   // close edit email window
    }

    // NO → only close alert
    @FXML
    private void handleNo() {
        if (alertStage != null) alertStage.close();
    }
}