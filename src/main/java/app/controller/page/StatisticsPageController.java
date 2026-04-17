package app.controller.page;

import app.core.ApiHandler;
import app.core.AutomationService;
import app.core.OnDataReceivedListener;
import app.core.Session;
import app.database.*;
import app.model.Suggestion;
import javafx.animation.AnimationTimer;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.chart.*;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import app.model.User;

import java.net.URL;
import java.time.LocalTime;
import java.util.*;

import javafx.scene.control.ChoiceBox;
import javafx.scene.text.Text;

public class StatisticsPageController implements OnDataReceivedListener {

    // Weather components
    @FXML private Label weatherText, temperature;
    @FXML private ImageView weatherImage;
    private static Image cachedWeatherImage;
    private static String cachedWeatherText, cachedTemperatureText;

    // Daily summaries components
    @FXML private Label appliance1, appliance2, appliance3, applianceOther, applianceTotal, noAppliancesLabel;
    @FXML private Label consumed1, consumed2, consumed3, consumedOther, consumedTotal;

    // Suggestions components
    @FXML private HBox suggestionButtonHBox;
    @FXML private Label suggestionLabel, noSuggestionLabel;
    @FXML private Button dismiss;

    // Charts components
    @FXML private Label billLegend;
    @FXML private LineChart<String, Number> energyChart;
    @FXML private CategoryAxis xAxis;
    @FXML private NumberAxis yAxis;
    private final XYChart.Series<String, Number> energyConsumedSeries = new XYChart.Series<>();
    private final XYChart.Series<String, Number> billPriceSeries = new XYChart.Series<>();
    private boolean isUpdating = false;
    @FXML private ChoiceBox<String> showByChoiceBox;
    @FXML private ChoiceBox<String> dataCountChoice;


    @Override
    public void onDataReceived() {
        updateDailySummary();
        updateSuggestion();
        updateChart();
    }

    @FXML private void initialize() {
        initializeWeather();
        AutomationService.addListener(this);
        updateDailySummary();
        updateSuggestion();
        initializeChart();
    }

    private void initializeWeather() {
        // Serve cache instantly if available
        if (cachedWeatherImage != null) {
            weatherImage.setImage(cachedWeatherImage);
            weatherText.setText(cachedWeatherText);
            temperature.setText(cachedTemperatureText);
            return; // no thread needed
        }

        // Set placeholder while loading for first run
        weatherImage.setImage(new Image(Objects.requireNonNull(getClass().getResource("/images/weather/not_available.png")).toExternalForm()));
        weatherText.setText("Loading...");
        temperature.setText("Temperature: ...");

        Thread weatherThread = new Thread(() -> {
            User currentUser = Session.getCurrentUser();
            if (currentUser == null) {
                Platform.runLater(() -> {
                    weatherText.setText("No Location Details");
                    temperature.setText("Temperature: N/A");
                });
                return;
            }

            String postalCode = "79100";
            Map.Entry<String, Double> weatherEntry = ApiHandler.fetchWeatherByPostal(postalCode);
            if (weatherEntry == null) {
                Platform.runLater(() -> {
                    weatherText.setText("No Location Details");
                    temperature.setText("Temperature: N/A");
                });
                return;
            }

            int hour = LocalTime.now().getHour();
            boolean isNight = hour < 6 || hour > 18;
            String weatherKey = weatherEntry.getKey().toLowerCase().replace(" ", "_");
            Image image = null;

            if (isNight) {
                String nightPath = "/images/weather/" + weatherKey + "_night.png";
                URL nightUrl = getClass().getResource(nightPath);
                if (nightUrl != null) image = new Image(nightUrl.toExternalForm());
            }

            if (image == null) {
                String dayPath = "/images/weather/" + weatherKey + ".png";
                URL dayUrl = getClass().getResource(dayPath);
                if (dayUrl != null) image = new Image(dayUrl.toExternalForm());
            }

            final Image finalImage = (image != null)
                    ? image
                    : new Image(Objects.requireNonNull(getClass().getResource("/images/not_available.png")).toExternalForm());
            final String finalWeather = weatherEntry.getKey();
            final String finalTemp    = "Temperature: " + String.format("%.1f", weatherEntry.getValue()) + "°C";

            // Save to cache before updating UI
            cachedWeatherImage     = finalImage;
            cachedWeatherText      = finalWeather;
            cachedTemperatureText  = finalTemp;

            Platform.runLater(() -> {
                weatherImage.setImage(finalImage);
                weatherText.setText(finalWeather);
                temperature.setText(finalTemp);
            });
        });

        weatherThread.setDaemon(true);
        weatherThread.start();
    }
    private void initializeChart() {
        // Chart series setup
        VBox.setVgrow(energyChart, Priority.NEVER);
        energyChart.getData().add(energyConsumedSeries);
        energyChart.getData().add(billPriceSeries);
        xAxis.setTickLabelRotation(0);

        // Choose box listener adding
        showByChoiceBox.getItems().addAll("Hour", "Day", "Week", "Month");
        showByChoiceBox.setValue("Day");
        showByChoiceBox.valueProperty().addListener((obs, oldValue, newValue) -> {
            if (newValue != null) {
                isUpdating = true;
                switch (showByChoiceBox.getValue()) {
                    case "Hour":
                        dataCountChoice.getItems().setAll("12 Hours", "18 Hours", "24 Hours");
                        dataCountChoice.setValue("12 Hours");
                        break;
                    case "Day":
                        dataCountChoice.getItems().setAll("7 Days", "14 Days", "21 Days");
                        dataCountChoice.setValue("7 Days");
                        break;
                    case "Week":
                        dataCountChoice.getItems().setAll("8 Weeks", "12 Weeks", "16 Weeks");
                        dataCountChoice.setValue("8 Weeks");
                        break;
                    case "Month":
                        dataCountChoice.getItems().setAll("6 Months", "9 Months", "12 Months");
                        dataCountChoice.setValue("6 Months");
                        break;
                }
                isUpdating = false;
                updateChart();
            }
        });
        dataCountChoice.getItems().addAll("7 Days", "14 Days", "21 Days");
        dataCountChoice.setValue("7 Days");
        dataCountChoice.valueProperty().addListener((obs, oldValue, newValue) -> {
            if (newValue != null && !isUpdating) {
                updateChart();
            }
        });
        updateChart();
    }

    private void updateDailySummary() {
        // Fetch user details
        User currentUser = Session.getCurrentUser();
        if (currentUser == null) {
            noAppliancesLabel.setVisible(true);
            return;
        }

        // Fetch user's appliances
        ArrayList<Map.Entry<String, Double>> topConsumedArrayList = EnergyConsumptionDatabase.getTop3AppliancesByUser(currentUser.getId());
        double otherConsumedValue = EnergyConsumptionDatabase.getOtherTotalByUser(currentUser.getId());
        double totalConsumedValue = otherConsumedValue;

        // Refreshing showing details
        noAppliancesLabel.setVisible(false);
        appliance1.setVisible(false);
        consumed1.setVisible(false);
        appliance2.setVisible(false);
        consumed2.setVisible(false);
        appliance3.setVisible(false);
        consumed3.setVisible(false);
        applianceOther.setVisible(false);
        consumedOther.setVisible(false);
        applianceTotal.setVisible(false);
        consumedTotal.setVisible(false);

        if (topConsumedArrayList.isEmpty()) {
            noAppliancesLabel.setVisible(true);
        } else {
            appliance1.setVisible(true);
            appliance1.setText(topConsumedArrayList.getFirst().getKey());
            consumed1.setVisible(true);
            consumed1.setText(String.format("%.1f", topConsumedArrayList.getFirst().getValue()));
            totalConsumedValue += topConsumedArrayList.getFirst().getValue();
            if (topConsumedArrayList.size() >= 2) {
                appliance2.setVisible(true);
                appliance2.setText(topConsumedArrayList.get(1).getKey());
                consumed2.setVisible(true);
                consumed2.setText(String.format("%.1f", topConsumedArrayList.get(1).getValue()));
                totalConsumedValue += topConsumedArrayList.get(1).getValue();
            }
            if (topConsumedArrayList.size() >= 3) {
                appliance3.setVisible(true);
                appliance3.setText(topConsumedArrayList.get(2).getKey());
                consumed3.setVisible(true);
                consumed3.setText(String.format("%.1f", topConsumedArrayList.get(2).getValue()));
                totalConsumedValue += topConsumedArrayList.get(2).getValue();
            }
            if (otherConsumedValue != 0) {
                applianceOther.setVisible(true);
                applianceOther.setText("Other Appliances");
                consumedOther.setVisible(true);
                consumedOther.setText(String.format("%.1f", otherConsumedValue));
            }
            applianceTotal.setVisible(true);
            applianceTotal.setText("Total");
            consumedTotal.setVisible(true);
            consumedTotal.setText(String.format("%.1f", totalConsumedValue));
        }
    }

    private void updateSuggestion() {
        // Fetch user details
        User currentUser = Session.getCurrentUser();
        if (currentUser == null) return;

        // Fetch new suggestion
        ArrayList<Suggestion> suggestionArrayList = SuggestionDatabase.getAllByUser(currentUser.getId());

        // All components reset
        suggestionLabel.setManaged(false);
        suggestionLabel.setVisible(false);
        suggestionButtonHBox.setManaged(false);
        suggestionButtonHBox.setVisible(false);
        noSuggestionLabel.setManaged(false);
        noSuggestionLabel.setVisible(false);

        // Shows the first two suggestions
        if (suggestionArrayList.isEmpty()) {
            noSuggestionLabel.setVisible(true);
            noSuggestionLabel.setManaged(true);
        } else {
            suggestionLabel.setVisible(true);
            suggestionLabel.setManaged(true);
            suggestionButtonHBox.setVisible(true);
            suggestionButtonHBox.setManaged(true);
            suggestionLabel.setText(suggestionArrayList.getFirst().getMessage());
            dismiss.setOnMouseClicked(e -> {
                SuggestionDatabase.deleteById(suggestionArrayList.getFirst().getSuggestionId());
                updateSuggestion();
            });
        }
    }

    private void updateChart() {
        // Fetch user details
        User currentUser = Session.getCurrentUser();
        if (currentUser == null) return;

        String showBy = showByChoiceBox.getValue();
        int dataCount = Integer.parseInt(dataCountChoice.getValue().split(" ")[0]);

        // Hide legend for bill if hourly
        if (showBy.equals("Hour")) {
            billLegend.setVisible(false);
            billLegend.setManaged(false);
        } else {
            billLegend.setVisible(true);
            billLegend.setManaged(true);
        }

        // Build data first, then insert all at once
        List<XYChart.Data<String, Number>> energyConsumedList = new ArrayList<>();
        switch (showBy) {
            case "Hour" -> energyConsumedList = EnergyConsumptionHourlyDatabase.getRecent(currentUser.getId(), dataCount);
            case "Day" -> energyConsumedList = EnergyConsumptionDailyDatabase.getRecent(currentUser.getId(), dataCount);
            case "Week" -> energyConsumedList = EnergyConsumptionWeeklyDatabase.getRecent(currentUser.getId(), dataCount);
            case "Month" -> energyConsumedList = EnergyConsumptionMonthlyDatabase.getRecent(currentUser.getId(), dataCount);
        }
        List<XYChart.Data<String, Number>> billPriceList = new ArrayList<>();
        switch (showBy) {
            case "Day" -> billPriceList = BillDailyDatabase.getRecent(currentUser.getId(), dataCount);
            case "Week" -> billPriceList = new ArrayList<>();
            case "Month" -> billPriceList = BillMonthlyDatabase.getRecent(currentUser.getId(), dataCount);
        }

        // Max value retrieve from the energy list (Energy always higher than bill)
        double maxValue = energyConsumedList.stream()
                .mapToDouble(d -> d.getYValue().doubleValue())
                .max()
                .orElse(0.0);

        // Round upperBound to a clean number
        double rawUpper = maxValue * 1.05;
        double magnitude = Math.pow(5, Math.floor(Math.log10(rawUpper)));
        double tickUnit = Math.ceil(rawUpper / 6.0 / magnitude) * magnitude;
        double upperBound = tickUnit * 6;

        // Set up the modification on y-axis
        yAxis.setLowerBound(0);
        yAxis.setUpperBound((maxValue != 0) ? upperBound : 6);
        yAxis.setTickUnit((maxValue != 0) ? tickUnit : 1);
        // Chart modification
        energyConsumedSeries.getData().clear();
        energyConsumedSeries.getData().addAll(energyConsumedList);
        billPriceSeries.getData().clear();
        billPriceSeries.getData().addAll(billPriceList);

        // Apply sparse labels by setting real key always, but blank display for skipped ones
        int maxLabels = 6;
        int step = (int) Math.ceil((double) energyConsumedList.size() / maxLabels);

        chartDelayFormatter(step, energyConsumedSeries.getData().size()); // call here
    }

    // Replace Platform.runLater with a scene pulse listener
    private void chartDelayFormatter(int step, int dataCount) {
        AnimationTimer timer = new AnimationTimer() {
            private int frameCount = 0;

            @Override
            public void handle(long now) {
                frameCount++;
                if (frameCount >= 3) { // wait a few frames for layout to settle
                    stop();
                    // Label formatting
                    int i = 0;
                    for (Node node : xAxis.getChildrenUnmodifiable()) {
                        if (node instanceof Text text) {
                            text.setVisible(i % step == 0);
                            text.setRotate(0);
                            if (dataCount >= 8) text.setTranslateY(-10);
                            i++;
                        }
                    }

                    if (energyConsumedSeries.getNode() != null)
                        energyConsumedSeries.getNode().setStyle("-fx-stroke: orangered;");
                    if (billPriceSeries.getNode() != null)
                        billPriceSeries.getNode().setStyle("-fx-stroke: dodgerblue;");

                    // Dot color
                    for (XYChart.Data<?, ?> data : energyConsumedSeries.getData()) {
                        if (data.getNode() != null)
                            data.getNode().setStyle("-fx-background-color: orangered, white;");
                    }
                    for (XYChart.Data<?, ?> data : billPriceSeries.getData()) {
                        if (data.getNode() != null)
                            data.getNode().setStyle("-fx-background-color: dodgerblue, white;");
                    }
                }
            }
        };
        timer.start();
    }

    private static List<XYChart.Data<String, Number>> getWeeklyBill(int dataCount) {
        Random random = new Random();
        List<XYChart.Data<String, Number>> returnList = new ArrayList<>();
        for (int i = dataCount; i >= 1; i--) {
            returnList.add(new XYChart.Data<>(String.format("%2d WEK", i), (75 * random.nextDouble())));
        }
        return returnList;
    }
}