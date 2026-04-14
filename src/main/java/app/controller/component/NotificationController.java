package app.controller.component;

import app.core.AutomationService;
import app.database.SuggestionDatabase;
import app.core.Session;
import app.model.Suggestion;
import app.model.User;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.List;

public class NotificationController {

    public Label noSuggestionLabel;
    @FXML
    private VBox suggestionBox;

    public void initialize() {
        updateSuggestions();
    }

    private void updateSuggestions() {
        // Reset UI
        suggestionBox.getChildren().clear();
        suggestionBox.setVisible(false);
        suggestionBox.setManaged(false);
        noSuggestionLabel.setVisible(false);
        noSuggestionLabel.setManaged(false);

        // User session checking
        User currentUser = Session.getCurrentUser();
        if (currentUser == null) {
            noSuggestionLabel.setVisible(true);
            noSuggestionLabel.setManaged(true);
            return;
        }

        // Data fetching & check data amount
        List<app.model.Suggestion> suggestionList = SuggestionDatabase.getAllByUser(currentUser.getId());
        if (suggestionList.isEmpty()) {
            noSuggestionLabel.setVisible(true);
            noSuggestionLabel.setManaged(true);
            return;
        }

        // ✅ Create container for EACH suggestion
        for (Suggestion suggestion : suggestionList) {
            suggestionBox.getChildren().add(createSuggestionCard(suggestion));
            suggestionBox.setVisible(true);
            suggestionBox.setManaged(true);
        }
    }

    private VBox createSuggestionCard(Suggestion suggestion) {
        // Box styling setup
        VBox card = new VBox();
        card.setStyle("-fx-background-color: #f7e897;" +
            "-fx-background-radius: 10;" +
            "-fx-padding: 10;" +
            "-fx-border-color: #d4b75c;" +
            "-fx-border-width: 1;" +
            "-fx-border-radius: 10;"
        );
        card.setSpacing(5);
        card.setFillWidth(true);
        card.setPadding(new Insets(10) );

        // Message label
        Label label = new Label(suggestion.getMessage());
        label.setWrapText(true);
        label.setStyle("-fx-font-size: 12px; -fx-text-fill: black;");
        label.setMaxWidth(Double.MAX_VALUE);

        // Button Creation
        Button dismiss = new Button("Dismiss");
        dismiss.setPrefWidth(50);
        dismiss.setStyle("-fx-background-color: #cca881; -fx-font-size: 10px; -fx-background-radius: 5;");
        dismiss.setOnMouseClicked(e -> {
            SuggestionDatabase.deleteById(suggestion.getSuggestionId());
            updateSuggestions();
            AutomationService.updateAllListener();
        });
        Button accept = new Button("Accept");
        accept.setPrefWidth(50);
        accept.setStyle("-fx-background-color: #894e00; -fx-text-fill: white; -fx-font-size: 10px; -fx-background-radius: 5;");

        // Button box creation
        HBox suggestionButtonHBox = new HBox(6);
        suggestionButtonHBox.setAlignment(Pos.CENTER_RIGHT);
        suggestionButtonHBox.getChildren().addAll(dismiss, accept);

        card.getChildren().addAll(label, suggestionButtonHBox);
        return card;
    }

}