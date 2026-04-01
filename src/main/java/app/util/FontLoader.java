package app.util;

import javafx.scene.text.Font;

/**
 * Font loading utility class.
 * To avoid some non-built-in font cannot be loaded from user's device.
 */
public class FontLoader {

    /**
     * Method to load all fonts.
     * Font paths should save at here.
     */
    public static void loadFonts() {
        load("/fonts/broadway-regular.ttf");
        load("/fonts/berlin-sans-fb-demibold.ttf");
        load("/fonts/arial-black.ttf");
        load("/fonts/BodoniMt.ttf");
    }

    /**
     * Specific font's loading method.
     * @param path The .ttf file path in resource for the font.
     */
    private static void load(String path) {
        Font f = Font.loadFont(FontLoader.class.getResourceAsStream(path), 10);
        if (f == null) {
            System.err.println("Failed to load font: " + path);
        } else {
            System.out.println("Loaded font: " + f.getName());
        }
    }
}