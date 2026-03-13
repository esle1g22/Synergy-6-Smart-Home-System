package app.controller.page;

import app.core.Navigator;
import app.core.Session;
import app.util.RememberUser;

import java.io.IOException;

public class SettingPageController {
    public void logOut() throws IOException {
        Session.removeCurrentUser();
        RememberUser.removeRememberedUser();
        Navigator.goTo("welcomepage", false);
    }
}