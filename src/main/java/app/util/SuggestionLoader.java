package app.util;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class SuggestionLoader {

    private static final List<String> suggestions = new ArrayList<>();

    static {
        try (InputStream is = SuggestionLoader.class.getResourceAsStream("/data/suggestions.txt");
             BufferedReader reader = new BufferedReader(new InputStreamReader(is))) {

            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (!line.isEmpty()) {
                    suggestions.add(line);
                }
            }

        } catch (IOException | NullPointerException e) {
            System.err.println("Failed to load suggestions: " + e.getMessage());
        }
    }

    public static String randomSuggestion() {
        if (suggestions.isEmpty()) {
            return null;
        }

        ThreadLocalRandom random = ThreadLocalRandom.current();

        // 50% chance to return null
        if (random.nextBoolean()) {
            return null;
        }

        return suggestions.get(random.nextInt(suggestions.size()));
    }
}