package app.controller.component;

import app.core.Navigator;

public class AboutUsController {
    public void backToSettingPage() {
        try {
            Navigator.goTo("settingpage", false);
        } catch (Exception e) {
            System.err.println("Page loading failed: " + e.getMessage());
        }
    }
}
