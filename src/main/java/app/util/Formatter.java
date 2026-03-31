package app.util;

import javafx.scene.control.TextFormatter;
import javafx.scene.control.TextInputControl;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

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

    public static LocalDateTime stringToDateTime(String stringDateTime) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        return LocalDateTime.parse(stringDateTime, formatter);
    }
}
