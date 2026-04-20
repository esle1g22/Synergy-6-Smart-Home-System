package app.core;

import app.database.ApplianceDatabase;
import app.model.PowerData;
import app.util.Formatter;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.net.URI;
import java.net.http.*;
import java.time.LocalDateTime;
import java.util.*;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/**
 * A class where will handle all API connection, includes ESP32.
 * This class handles:
 * - ESP32 connection to the internet.
 * - ESP32 switch control.
 * - ESP32 data fetching.
 */
public class ApiHandler {

    /** Initialize of the API HTTP Client **/
    private static final HttpClient client = HttpClient.newHttpClient();
    private static final String API_KEY;

    // Run once to get the key in .env
    static {
        String key = null;
        String envFilePath = System.getProperty("user.dir") + "/.env";
        try (BufferedReader reader = new BufferedReader(new FileReader(envFilePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("=", 2);
                if (parts.length == 2 && parts[0].trim().equals("METEOSOURCE_API_KEY")) {
                    key = parts[1].trim();
                    break;
                }
            }
        } catch (IOException e) {
            System.err.println("Failed to read .env: " + e.getMessage());
        }
        API_KEY = key;
    }



    /**
     * Testing main function to run the function in this class.
     */
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.print("Enter your option: ");
        String name = scanner.nextLine();
        ApiHandler apiHandler = new ApiHandler();
        switch (Integer.parseInt(name)) {
            case 1:
                System.out.println(apiHandler.toggleSwitch(1));
                break;
            case 2:
                System.out.println(apiHandler.getData(1));
                break;
            case 3:
                for (int i = 0; i < 5; i++) {
                    System.out.println(apiHandler.connectInternet("wpa", "USMC", "hyo1u23", "Onghuayu123"));
                }
                break;
            case 4:
                System.out.println(fetchWeatherByPostal("79100"));
        }
    }

    /**
     * To run this function, please connect to the ESP32 access point.
     * The function help to post API to the ESP32, with normal and WPA2 mode.
     * @param mode "normal" for the normal Wi-Fi, "wpa" for enterprise mode such as University.
     * @param ssid Wi-Fi name.
     * @param username Username for wpa mode, if normal mode keep null.
     * @param password Password for Wi-Fi.
     * @return Return null if failed, if success a list with [MAC, IP].
     */
    public ArrayList<String> connectInternet(String mode, String ssid, String username, String password) {
        try {
            // Return value holder
            ArrayList<String> returnArrayList = new ArrayList<>();

            // POST data as URL-encoded
            String formData = "type=" + mode
                    + "&ssid=" + ssid
                    + "&username=" + username
                    + "&password=" + password;
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("http://192.168.4.1/connect"))
                    .header("Content-Type", "application/x-www-form-urlencoded")
                    .POST(HttpRequest.BodyPublishers.ofString(formData))
                    .build();
            HttpResponse<String> response = HttpClient.newHttpClient()
                    .send(request, HttpResponse.BodyHandlers.ofString());

            // Check HTTP status first
            int statusCode = response.statusCode();
            if (statusCode == 200) {
                // Parse JSON body
                JsonObject jsonObject = JsonParser
                        .parseString(response.body())
                        .getAsJsonObject();

                // If success then save details for return
                String status = jsonObject.get("status").getAsString();
                if (status.equals("success")) {
                    if (jsonObject.has("mac")) {
                        String ipAddress = jsonObject.get("mac").getAsString();
                        returnArrayList.add(ipAddress);
                    }
                    if (jsonObject.has("ip")) {
                        String ipAddress = jsonObject.get("ip").getAsString();
                        returnArrayList.add(ipAddress);
                    }
                } else {
                    System.out.println("Connection failed");
                }
            } else if (statusCode == 404) {
                System.out.println("Endpoint not found (404)");
            } else {
                System.out.println("HTTP Error: " + statusCode);
            }
            if (returnArrayList.isEmpty()) returnArrayList = null;
            return returnArrayList;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * To run this function, please make sure ESP32 connect to the Wi-Fi.
     * Dummy mode if boolean passed.
     * @param status Previous state of the switch.
     * @return The status of switch in dummy mode.
     */
    public boolean toggleSwitch(boolean status) {
        return !status;
    }

    /**
     * To run this function, please make sure ESP32 connect to the Wi-Fi.
     * Dummy code build to have an internal state, it switches off if it is on.
     * @param applianceID The appliance ID of the device wanted to control.
     * @return The status of switch, if failed also shows false.
     */
    public boolean toggleSwitch(int applianceID) {
        try {
            /* WAITING : Need a MAC to IP function */
            String ipAddress = "10.100.16.150";
            String api = "http://" + ipAddress + "/toggle";

            // POST data as URL-encoded
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(api))
                    .GET()
                    .build();
            HttpResponse<String> response =
                    client.send(request, HttpResponse.BodyHandlers.ofString());

            // Check HTTP status first
            int statusCode = response.statusCode();
            if (statusCode == 200) {
                // Parse JSON body
                JsonObject jsonObject = JsonParser
                        .parseString(response.body())
                        .getAsJsonObject();

               return jsonObject.get("status").getAsBoolean();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        // If didn't stop then always return false
        return false;
    }

    /**
     * To run this function, please make sure ESP32 connect to the Wi-Fi.
     * Dummy code build return data randomly.
     * @param dataCount The dummy data count required.
     * @return A list of PowerData where include.
     */
    public ArrayList<PowerData> getDummyData(int dataCount) {
        int intervalMinutes = AutomationService.getIntervalMinutes();
            Random random = new Random();
            ArrayList<PowerData> dummyDataList = new ArrayList<>();
            for (int i=0; i < dataCount; i++) {
                PowerData dummyData = new PowerData(getCurrentTime(intervalMinutes, intervalMinutes),
                        getCurrentTime(intervalMinutes, 0),
                        (10 * random.nextDouble()) / 1000);
                dummyDataList.add(dummyData);
            }
            return dummyDataList;
    }

    /**
     * Current time generator.
     * @return The current time rounded by the interval value.
     */
    public static LocalDateTime getCurrentTime(int intervalMinutes, int offset) {

        LocalDateTime now = LocalDateTime.now();

        // Round minute down to last multiple of 2
        int roundedMinute = (now.getMinute() / intervalMinutes) * intervalMinutes;

        return now
                .withMinute(roundedMinute)
                .withSecond(0)
                .withNano(0)
                .minusMinutes(offset);
    }

    /**
     * To run this function, please make sure ESP32 connect to the Wi-Fi.
     * Dummy code build return data randomly.
     * @param applianceID The appliance ID of the device wanted to control.
     * @return A list of PowerData where include.
     */
    public ArrayList<PowerData> getData(int applianceID) {
        try {
            // WAITING : Need an App ID to IP function
            String ipAddress = ApplianceDatabase.getIpById(applianceID);
            String api = "http://" + ipAddress + "/data";

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(api))
                    .GET()
                    .build();
            HttpResponse<String> response =
                    client.send(request, HttpResponse.BodyHandlers.ofString());

            // List preparation & json conversion
            ArrayList<PowerData> returnDataList = new ArrayList<>();
            JsonObject jsonObject = JsonParser.parseString(response.body()).getAsJsonObject();
            JsonArray readings = jsonObject.getAsJsonArray("readings");

            // Json data append to list
            for (JsonElement entry : readings) {
                JsonObject obj = entry.getAsJsonObject();
                String startTimestamp = obj.get("start_timestamp").getAsString();
                String endTimestamp = obj.get("end_timestamp").getAsString();
                double power     = obj.get("power_consumed").getAsDouble();
                PowerData returnData = new PowerData(
                        Formatter.stringToDateTime(startTimestamp),
                        Formatter.stringToDateTime(endTimestamp),
                        power
                );
                returnDataList.add(returnData);
            }

            return returnDataList;
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("No data available.");
        }
        ApplianceDatabase.updateIpById(applianceID, null);
        return null;
    }

    public static Map.Entry<String, Double> fetchWeatherByPostal(String postalCode) {
        try {
            String urlStr = "https://www.meteosource.com/api/v1/free/point?place_id=postal-my-"
                    + postalCode + "&sections=current&language=en&units=auto&key=" + API_KEY;
            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(urlStr))
                    .GET()
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            JsonElement root = JsonParser.parseString(response.body());
            JsonObject json = root.getAsJsonObject();
            JsonObject current = json.getAsJsonObject("current");

            String weather = current.get("summary").getAsString();
            double temperature = current.get("temperature").getAsDouble();

            return new AbstractMap.SimpleEntry<>(weather, temperature);

        } catch (Exception e) {
            System.err.println("Failed to fetch weather for postcode " + postalCode + ": " + e.getMessage());
            return null;
        }
    }
}