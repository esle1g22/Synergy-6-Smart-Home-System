package app.model;

import java.util.Map;
import java.util.Set;

public class WeatherCodeMap {

    public static final Map<Integer, String> WEATHER_MAP = Map.ofEntries(
            Map.entry(1, "not_available"),
            Map.entry(2, "sunny"),
            Map.entry(3, "mostly_sunny"),
            Map.entry(4, "partly_sunny"),
            Map.entry(5, "mostly_cloudy"),
            Map.entry(6, "cloudy"),
            Map.entry(7, "overcast"),
            Map.entry(8, "overcast_with_low_clouds"),
            Map.entry(9, "fog"),
            Map.entry(10, "light_rain"),
            Map.entry(11, "rain"),
            Map.entry(12, "possible_rain"),
            Map.entry(13, "rain_shower"),
            Map.entry(14, "thunderstorm"),
            Map.entry(15, "local_thunderstorms"),
            Map.entry(16, "light_snow"),
            Map.entry(17, "snow"),
            Map.entry(18, "possible_snow"),
            Map.entry(19, "snow_shower"),
            Map.entry(20, "rain_and_snow"),
            Map.entry(21, "possible_rain_and_snow"),
            Map.entry(22, "rain_and_snow"),
            Map.entry(23, "freezing_rain"),
            Map.entry(24, "possible_freezing_rain"),
            Map.entry(25, "hail"),
            Map.entry(26, "clear"),
            Map.entry(27, "mostly_clear"),
            Map.entry(28, "partly_clear"),
            Map.entry(29, "mostly_cloudy"),
            Map.entry(30, "cloudy"),
            Map.entry(31, "overcast_with_low_clouds"),
            Map.entry(32, "rain_shower"),
            Map.entry(33, "local_thunderstorms"),
            Map.entry(34, "snow_shower"),
            Map.entry(35, "rain_and_snow"),
            Map.entry(36, "possible_freezing_rain")
    );

    // --- NEW: Solar efficiency enum ---
    public enum SolarEfficiency {
        EFFICIENT,
        MODERATE,
        NOT_EFFICIENT
    }

    // --- Weather ID categories ---
    private static final Set<Integer> EFFICIENT_IDS = Set.of(
            2, 3, 26, 27
    );

    private static final Set<Integer> MODERATE_IDS = Set.of(
            4, 5, 6, 7, 8, 9,
            28, 29, 30, 31
    );

    // --- Main method: return String ---
    public static String getSolarEfficiency(int weatherId) {

        if (EFFICIENT_IDS.contains(weatherId))
            return "efficient";

        if (MODERATE_IDS.contains(weatherId))
            return "moderate";

        return "not_efficient";
    }

    // --- OPTIONAL: Boolean helper ---
    public static boolean isSolarEfficient(int weatherId) {
        return EFFICIENT_IDS.contains(weatherId);
    }

}