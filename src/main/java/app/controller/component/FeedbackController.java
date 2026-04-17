package app.controller.component;

import app.core.Navigator;
import app.core.Session;
import app.database.FeedbackDatabase;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;

import java.io.IOException;

public class FeedbackController {

    @FXML
    private TextArea feedbackTextArea;

    @FXML
    private Label successLabel;

    @FXML
    private Label errorLabel;

    @FXML
    private void backToSettingPage(MouseEvent event) {
        try {
            Navigator.goTo("settingpage", false);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void submitFeedback() {
        String feedback = feedbackTextArea.getText().trim();

        // Clear previous messages
        successLabel.setText("");
        errorLabel.setText("");

        if (feedback.isEmpty()) {
            errorLabel.setText("Please enter feedback before submitting.");
            return;
        }

        int userId = Session.getCurrentUser().getId();

        boolean success = FeedbackDatabase.saveFeedback(userId, feedback);

        if (success) {
            successLabel.setText("Feedback submitted successfully!");
            feedbackTextArea.clear();
        } else {
            errorLabel.setText("Failed to submit feedback. Please try again.");
        }
    }

    @FXML
    private void closeWindow() {
        Stage stage = (Stage) feedbackTextArea.getScene().getWindow();
        stage.close();
    }
}