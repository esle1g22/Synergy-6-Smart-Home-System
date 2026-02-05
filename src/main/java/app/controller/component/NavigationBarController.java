package app.controller.component;

import app.core.Navigator;
import javafx.fxml.FXML;
import javafx.scene.layout.StackPane;

import java.util.ArrayList;

public class NavigationBarController {
    // Extract nodes from fxml
    @FXML
    private StackPane contentPane;

    public static void changePage(String page) {
        try {
            Navigator.goTo(page);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void updateNavigationBar() {
        System.out.println("");
    }
}
