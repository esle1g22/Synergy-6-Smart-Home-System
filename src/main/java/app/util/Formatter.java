package app.util;

import javafx.scene.control.TextFormatter;
import javafx.scene.control.TextInputControl;

public class Formatter {
    public static TextFormatter<String> noSpaceFormatter() {
        return new TextFormatter<>(change -> {
            if (change.getControlNewText().matches("\\S*")) {
                return change;
            }
            return null;
        });
    }

    public static void limitWords(TextInputControl field, int maxLength) {
        field.textProperty().addListener((obs, oldValue, newValue) -> {
            if (newValue.length() > maxLength) {
                field.setText(oldValue);
            }
        });
    }
}
