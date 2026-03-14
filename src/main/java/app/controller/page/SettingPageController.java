package app.controller.page;

import app.core.Navigator;
import app.core.Session;
import app.util.RememberUser;
import javafx.fxml.FXML;

import java.io.IOException;

public class SettingPageController {
    @FXML
    private void handleLogOutLabel() {
        System.out.println("Log Out pressed!");
        try {
            logOut();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleDeleteAccountLabel() {
        System.out.println("Delete Account pressed!");
    }

    @FXML
    private void handleBackLabel() {
        System.out.println("Back pressed!");
        try {
            Navigator.goTo("mainlayout", false); // false = don't reset the session
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void logOut() throws IOException {
        Session.removeCurrentUser();
        RememberUser.removeRememberedUser();
        Navigator.goTo("welcomepage", false);
    }
}