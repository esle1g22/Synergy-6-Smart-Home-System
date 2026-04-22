package app.util;

import javafx.scene.control.TextField;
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
        field.setTextFormatter(new TextFormatter<>(change -> {
            if (change.getControlNewText().length() <= maxLength) {
                return change;
            }
            return null;
        }));
    }

    public static void onlyInteger(TextInputControl field) {
        field.setTextFormatter(new TextFormatter<>(change -> {
            String newText = change.getControlNewText();
            if (newText.matches("\\d*")) {
                return change; // allow
            }
            return null; // reject non-integer input
        }));
    }

    public static TextFormatter<String> emailFormatter() {
        return new TextFormatter<>(change -> {
            String newText = change.getControlNewText();

            // no space + max 30 + valid characters
            if (newText.length() > 30) return null;
            if (newText.contains(" ")) return null;

            if (newText.matches("[A-Za-z0-9@._+\\-]*")) {
                return change;
            }

            return null;
        });
    }

    public static LocalDateTime stringToDateTime(String stringDateTime) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        return LocalDateTime.parse(stringDateTime, formatter);
    }

    public static void setDouble4DecimalFormat(TextInputControl field) {
        field.textProperty().addListener((observable, oldValue, newValue) -> {
            // Allow empty field
            if (newValue.isEmpty()) {
                return;
            }
            // Regex: digits + optional decimal with up to 4 places
            if (!newValue.matches("\\d*(\\.\\d{0,4})?")) {
                field.setText(oldValue);
            }
        });
    }

    public static String formatWhole(double value) {
        return String.valueOf((int) Math.round(value));
    }

    public static String formatOneDecimal(double value) {
        return String.format("%.1f", value);
    }

    public static double parseDoubleSafe(String value) {
        if (value == null) return 0.0;
        value = value.trim();
        if (value.isEmpty()) return 0.0;
        if (value.startsWith(".")) value = "0" + value;
        if (value.equals("-") || value.equals("-.")) return 0.0;

        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }

    public static LocalDateTime getCurrentRoundedDown(int intervalMinutes) {
        LocalDateTime now = LocalDateTime.now();

        int minute = now.getMinute();
        int roundedMinute = (minute / intervalMinutes) * intervalMinutes;

        return now
                .withMinute(roundedMinute)
                .withSecond(0)
                .withNano(0);
    }
}
