package app.controller.page;

import app.core.Session;
import app.model.Suggestion;
import app.util.Formatter;
import javafx.animation.AnimationTimer;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.chart.*;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import app.model.User;

import java.util.*;

import javafx.scene.control.ChoiceBox;
import javafx.scene.text.Text;

public class StatisticsPageController {

    @FXML
    private ImageView backgroundImage7, backgroundImage8;

    // Daily summaries components
    @FXML private Label appliance1, appliance2, appliance3, applianceOther, applianceTotal;
    @FXML private Label consumed1, consumed2, consumed3, consumedOther, consumedTotal;

    // Suggestions components
    @FXML private HBox suggestionButtonHBox;
    @FXML private Label suggestionLabel, noSuggestionLabel;
    @FXML private Button dismiss;

    // Charts components
    @FXML private LineChart<String, Number> energyChart;
    @FXML private CategoryAxis xAxis;
    @FXML private NumberAxis yAxis;
    private final XYChart.Series<String, Number> energyConsumedSeries = new XYChart.Series<>();
    private final XYChart.Series<String, Number> billPriceSeries = new XYChart.Series<>();
    private boolean isUpdating = false;
    @FXML private ChoiceBox<String> showByChoiceBox;
    @FXML private ChoiceBox<String> dataCountChoice;


    @FXML private void initialize() {
        updateDailySummary();
        updateSuggestion();
        initializeChart();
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
        if (currentUser == null) return;

        // Fetch user's appliances
        ArrayList<Map.Entry<String, Double>> topConsumedArrayList = new ArrayList<>(); //-- DATABASE FETCHING FUNCTION PENDING --//
        double otherConsumedValue = 13; //-- DATABASE FETCHING FUNCTION PENDING --//
        double totalConsumedValue = otherConsumedValue;
        topConsumedArrayList.add(new AbstractMap.SimpleEntry<>("Appliance One", 10.5));
        topConsumedArrayList.add(new AbstractMap.SimpleEntry<>("Appliance Two", 5.5));
        topConsumedArrayList.add(new AbstractMap.SimpleEntry<>("Appliance Three", 4.5));

        // Refreshing showing details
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
            appliance1.setVisible(true);
            appliance1.setText("No appliance found ~~");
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
        ArrayList<Suggestion> suggestionArrayList = new ArrayList<>(); //-- DATABASE FETCHING FUNCTION PENDING --//
        suggestionArrayList.add(new Suggestion(1,1,"hhhh",1.0, false, Formatter.stringToDateTime("2026-04-10 15:00:00")));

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
            dismiss.setOnMouseClicked(e -> System.out.println(suggestionArrayList.getFirst().getSuggestionId())); //-- DATABASE FETCHING FUNCTION PENDING --//
        }
    }

    private void updateChart() {
        String showBy = showByChoiceBox.getValue();
        int dataCount = Integer.parseInt(dataCountChoice.getValue().split(" ")[0]);

        // Build data first, then insert all at once
        List<XYChart.Data<String, Number>> energyConsumedList = new ArrayList<>();
        switch (showBy) {
            case "Hour" -> energyConsumedList = getHourlyData(dataCount);
            case "Day" -> energyConsumedList = getDailyData(dataCount);
            case "Week" -> energyConsumedList = getWeeklyData(dataCount);
            case "Month" -> energyConsumedList = getMonthlyData(dataCount);
        }
        List<XYChart.Data<String, Number>> billPriceList = new ArrayList<>();
        switch (showBy) {
            case "Day" -> billPriceList = getDailyBill(dataCount);
            case "Week" -> billPriceList = getWeeklyBill(dataCount);
            case "Month" -> billPriceList = getMonthlyBill(dataCount);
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

        yAxis.setLowerBound(0);
        yAxis.setUpperBound(upperBound);
        yAxis.setTickUnit(tickUnit);

        // Chart modification
        energyConsumedSeries.getData().clear();
        energyConsumedSeries.getData().addAll(energyConsumedList);
        billPriceSeries.getData().clear();
        billPriceSeries.getData().addAll(billPriceList);

        // Apply sparse labels by setting real key always, but blank display for skipped ones
        int maxLabels = 6;
        int step = (int) Math.ceil((double) energyConsumedList.size() / maxLabels);

        applyAxisLabelFormat(step, energyConsumedSeries.getData().size()); // call here
    }

    // Replace Platform.runLater with a scene pulse listener
    private void applyAxisLabelFormat(int step, int dataCount) {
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

    private static List<XYChart.Data<String, Number>> getHourlyData(int dataCount) {
        Random random = new Random();
        List<XYChart.Data<String, Number>> returnList = new ArrayList<>();
        for (int i = dataCount; i >= 1; i--) {
            returnList.add(new XYChart.Data<>(String.format("%2d HOR", i), (3 * random.nextDouble())));
        }
        return returnList;
    }

    private static List<XYChart.Data<String, Number>> getDailyData(int dataCount) {
        Random random = new Random();
        List<XYChart.Data<String, Number>> returnList = new ArrayList<>();
        for (int i = dataCount; i >= 1; i--) {
            returnList.add(new XYChart.Data<>(String.format("%2d DAY", i), (15 * random.nextDouble())));
        }
        return returnList;
    }

    private static List<XYChart.Data<String, Number>> getWeeklyData(int dataCount) {
        Random random = new Random();
        List<XYChart.Data<String, Number>> returnList = new ArrayList<>();
        for (int i = dataCount; i >= 1; i--) {
            returnList.add(new XYChart.Data<>(String.format("%2d WEK", i), (100 * random.nextDouble())));
        }
        return returnList;
    }

    private static List<XYChart.Data<String, Number>> getMonthlyData(int dataCount) {
        Random random = new Random();
        List<XYChart.Data<String, Number>> returnList = new ArrayList<>();
        for (int i = dataCount; i >= 1; i--) {
            returnList.add(new XYChart.Data<>(String.format("%2d MON", i), (600 * random.nextDouble()))); // fixed "Week" -> "Month"
        }
        return returnList;
    }

    private static List<XYChart.Data<String, Number>> getDailyBill(int dataCount) {
        Random random = new Random();
        List<XYChart.Data<String, Number>> returnList = new ArrayList<>();
        for (int i = dataCount; i >= 1; i--) {
            returnList.add(new XYChart.Data<>(String.format("%2d DAY", i), (10 * random.nextDouble())));
        }
        return returnList;
    }

    private static List<XYChart.Data<String, Number>> getWeeklyBill(int dataCount) {
        Random random = new Random();
        List<XYChart.Data<String, Number>> returnList = new ArrayList<>();
        for (int i = dataCount; i >= 1; i--) {
            returnList.add(new XYChart.Data<>(String.format("%2d WEK", i), (75 * random.nextDouble())));
        }
        return returnList;
    }

    private static List<XYChart.Data<String, Number>> getMonthlyBill(int dataCount) {
        Random random = new Random();
        List<XYChart.Data<String, Number>> returnList = new ArrayList<>();
        for (int i = dataCount; i >= 1; i--) {
            returnList.add(new XYChart.Data<>(String.format("%2d MON", i), (400 * random.nextDouble()))); // fixed "Week" -> "Month"
        }
        return returnList;
    }
}