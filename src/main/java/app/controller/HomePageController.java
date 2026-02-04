package app.controller;

import app.core.AppState;
import app.core.Navigator;
import app.model.User;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;

public class HomePageController {

    @FXML
    private TextField usernameField;

    @FXML
    private void onLogin() {
        String name = usernameField.getText();
        AppState.currentUser = new User(name);
        Navigator.goTo("home");
    }
}