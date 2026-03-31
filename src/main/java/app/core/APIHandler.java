package app.core;

import app.model.PowerData;

import java.io.IOException;
import java.net.URI;
import java.net.http.*;
import java.util.ArrayList;

public class APIHandler {
    public static void main(String[] args) throws IOException, InterruptedException {
        APIHandler apiHandler = new APIHandler();
        apiHandler.toggleSwitch("ABCD");
        apiHandler.getData("ABCD");
    }


    public boolean toggleSwitch(String mac) throws IOException, InterruptedException {

        /* WAITING : Need a MAC to IP function */
        String ipAddress = "10.100.16.88";
        String api = "http://" + ipAddress + "/toggle";

        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(api))
                .GET()
                .build();
        HttpResponse<String> response =
                client.send(request, HttpResponse.BodyHandlers.ofString());

        /* WAITING : Will change to return base on api return value, open = 1 */
        System.out.println(response.body());
        return true;
    }

    public ArrayList<PowerData> getData(String mac) throws IOException, InterruptedException {

        /* WAITING : Need a MAC to IP function */
        String ipAddress = "10.100.16.88";
        String api = "http://" + ipAddress + "/data";

        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(api))
                .GET()
                .build();
        HttpResponse<String> response =
                client.send(request, HttpResponse.BodyHandlers.ofString());

        /* WAITING : Will change to return base on api return value, in form of (data, date, power) */
        System.out.println(response.body());
        return null;
    }
}