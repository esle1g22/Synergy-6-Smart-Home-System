package app.core;

import app.model.PowerData;
import app.util.Formatter;
import java.io.IOException;
import java.net.URI;
import java.net.http.*;
import java.util.ArrayList;
import java.util.Random;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/**
 * A class where will handle all API connection, includes ESP32.
 * This class handles:
 * - ESP32 connection to the internet.
 * - ESP32 switch control.
 * - ESP32 data fetching.
 */
public class APIHandler {

    /** Initialize of the API HTTP Client **/
    private static final HttpClient client = HttpClient.newHttpClient();
    /** Dummy variable for the switch status **/
    private boolean dummySwitch = false;


    /**
     * Testing main function to run the function in this class.
     * @throws IOException When the client shutdown.
     * @throws InterruptedException The POST been interrupted
     */
    public static void main(String[] args) throws IOException, InterruptedException {
        APIHandler apiHandler = new APIHandler();
        // apiHandler.toggleSwitch("ABCD");
        //System.out.println(apiHandler.getData("ABCD").getFirst().getValue());
        System.out.println(apiHandler.connectInternet("normal", "Ong-2.4G", "", "unifi6601"));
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
     * Dummy code build to have an internal state, it switches off if it is on.
     * @param mac The MAC address of the device wanted to control.
     * @throws IOException The client has been shutdown.
     * @throws InterruptedException The post been interrupted.
     * @return The status of switch, if failed also shows false.
     */
    public boolean toggleSwitch(String mac) throws IOException, InterruptedException {

        /* WAITING : Need a MAC to IP function */
        String ipAddress = "10.100.16.90";
        String api = "http://" + ipAddress + "/toggle";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(api))
                .GET()
                .build();
        HttpResponse<String> response =
                client.send(request, HttpResponse.BodyHandlers.ofString());

        /* WAITING : Will change to return base on api return value, open = 1 */
        System.out.println(response.body());

        /* Dummy code to get turn on or off */
        dummySwitch = !dummySwitch;
        return dummySwitch;
    }

    /**
     * To run this function, please make sure ESP32 connect to the Wi-Fi.
     * Dummy code build return data randomly.
     * @param mac The MAC address of the device wanted to control.
     * @throws IOException The client has been shutdown.
     * @throws InterruptedException The post been interrupted.
     * @return A list of PowerData where include.
     */
    public ArrayList<PowerData> getData(String mac) throws IOException, InterruptedException {
        /* WAITING : Need a MAC to IP function
        String ipAddress = "10.100.16.90";
        String api = "http://" + ipAddress + "/data";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(api))
                .GET()
                .build();
        HttpResponse<String> response =
                client.send(request, HttpResponse.BodyHandlers.ofString());

        /* WAITING : Will change to return base on api return value, in form of (data, date, power)
        System.out.println(response.body());*/

        Random random = new Random();
        ArrayList<PowerData> dummyDataList = new ArrayList<>();
        PowerData dummyData = new PowerData("hourly",
                Formatter.stringToDateTime("2026-03-31 10:00:00"),
                10 * random.nextDouble());
        dummyDataList.add(dummyData);
        return dummyDataList;
    }
}