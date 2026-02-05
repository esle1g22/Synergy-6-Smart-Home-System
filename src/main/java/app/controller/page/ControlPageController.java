package app.controller.page;

import app.core.Navigator;

public class ControlPageController {
    public void testPage() {
        Navigator.goTo("testpage");
        System.out.println("Huh");
    }
}