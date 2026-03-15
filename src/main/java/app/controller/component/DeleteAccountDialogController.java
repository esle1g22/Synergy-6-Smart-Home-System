package app.controller.component;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.stage.Stage;

public class DeleteAccountDialogController {
    @FXML
    private Label messageLabel;

    private boolean answer;

    public boolean getAnswer() {
        return answer;
    }

    @FXML
    private void handleYes() {
        answer = true;
        close();
    }

    @FXML
    private void handleNo() {
        answer = false;
        close();
    }

    private void close() {
        Stage stage = (Stage) messageLabel.getScene().getWindow();
        stage.close();
    }
}
