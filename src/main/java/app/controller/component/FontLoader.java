package app.controller.component;

import javafx.scene.text.Font;

public class FontLoader {

    public static void loadFonts() {
        load("/fonts/broadway-regular.ttf");
        load("/fonts/berlin-sans-fb-demibold.ttf");
        load("/fonts/arial-black.ttf");
        load("/fonts/BodoniMt.ttf");
    }

    private static void load(String path) {
        Font f = Font.loadFont(FontLoader.class.getResourceAsStream(path), 10);
        if (f == null) {
            System.err.println("Failed to load font: " + path);
        } else {
            System.out.println("Loaded font: " + f.getName());
        }
    }
}