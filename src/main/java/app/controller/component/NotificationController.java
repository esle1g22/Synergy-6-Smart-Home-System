package app.controller.component;

import app.database.SuggestionDatabase;
import app.core.Session;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.VBox;

import java.util.List;

public class NotificationController {

    @FXML
    private VBox suggestionBox;

    public void initialize() {
        loadSuggestions();
    }

    private void loadSuggestions() {
        suggestionBox.getChildren().clear();

        int currentUserId = Session.getCurrentUser() != null ? Session.getCurrentUser().getId() : -1;

        if (currentUserId == -1) {
            suggestionBox.getChildren().add(createNoSuggestionLabel());
            return;
        }

        // ✅ Fetch data FIRST
        List<SuggestionDatabase.Suggestion> suggestions =
                SuggestionDatabase.getSuggestionsForToday(currentUserId);

        // ✅ No data
        if (suggestions == null || suggestions.isEmpty()) {
            suggestionBox.getChildren().add(createNoSuggestionLabel());
            return;
        }

        // ✅ Create container for EACH suggestion
        for (SuggestionDatabase.Suggestion s : suggestions) {
            suggestionBox.getChildren().add(createSuggestionCard(s.getMessage()));
        }
    }

    private VBox createSuggestionCard(String message) {
        VBox card = new VBox();
        card.setStyle(
                "-fx-background-color: #f7e897;" +
                        "-fx-background-radius: 10;" +
                        "-fx-padding: 10;" +
                        "-fx-border-color: #d4b75c;" +
                        "-fx-border-width: 1;" +
                        "-fx-border-radius: 10;"
        );
        card.setSpacing(5);
        card.setFillWidth(true); // let children fill the width

        Label label = new Label(message);
        label.setWrapText(true);
        label.setStyle("-fx-font-size: 12px; -fx-text-fill: black;");
        label.setMaxWidth(Double.MAX_VALUE);

        // Bind label width to card width minus padding
        label.prefWidthProperty().bind(card.widthProperty().subtract(10));

        card.getChildren().add(label);

        return card;
    }

    private Label createNoSuggestionLabel() {
        Label label = new Label("No notifications available");
        label.setStyle("-fx-text-fill: grey; -fx-font-size: 14px;");
        return label;
    }
}