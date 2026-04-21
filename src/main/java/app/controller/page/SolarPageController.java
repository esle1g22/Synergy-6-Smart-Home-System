package app.controller.page;

import app.core.Session;
import app.database.*;
import app.model.User;
import javafx.animation.AnimationTimer;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Arc;
import javafx.scene.text.Text;

import java.util.ArrayList;
import java.util.List;

public class SolarPageController {

    @FXML private Label efficiencyLabel, generationLabel, consumptionLabel, batteryLabel;

    @FXML private Arc efficiencyGreenArc, efficiencyRedArc, generationGreenArc, generationRedArc;
    @FXML private Arc consumptionGreenArc, consumptionRedArc, batteryGreenArc, batteryRedArc;

    // Charts components
    @FXML
    private Label billLegend;
    @FXML
    private LineChart<String, Number> energyChart;
    @FXML
    private CategoryAxis xAxis;
    @FXML
    private NumberAxis yAxis;
    private final XYChart.Series<String, Number> totalConsumedSeries = new XYChart.Series<>();
    private final XYChart.Series<String, Number> solarConsumedSeries = new XYChart.Series<>();
    private final XYChart.Series<String, Number> gridConsumedSeries = new XYChart.Series<>();
    private boolean isUpdating = false;
    @FXML
    private ChoiceBox<String> showByChoiceBox;
    @FXML
    private ChoiceBox<String> dataCountChoiceBox;

    @FXML
    public void initialize() {
        loadDummyCardData();
        initializeChart();
    }

    // Waiting for values from database so using dummy values for now
    private void loadDummyCardData() {
        updateEfficiencyPanel(90);
        updateGenerationPanel(9.0);
        updateConsumptionPanel(3.0);
        updateBatteryPanel(85);
    }

    private void updateEfficiencyPanel(double value) {
        String status = getEfficiencyStatus(value);
        efficiencyLabel.setText("Solar Panel Efficiency\n" + formatWhole(value) + "% - " + status);
        // Efficiency gauge is out of 100
        updateGauge(efficiencyGreenArc, efficiencyRedArc, value, 100.0);
    }

    private void updateGenerationPanel(double value) {
        String status = getGenerationStatus(value);
        generationLabel.setText("Solar Power Generation\n" + formatOneDecimal(value) + "kW - " + status);
        // Assume generation max is 10 kW for now
        updateGauge(generationGreenArc, generationRedArc, value, 10.0);
    }

    private void updateConsumptionPanel(double value) {
        String status = getConsumptionStatus(value);
        consumptionLabel.setText("Energy Consumption\n" + formatOneDecimal(value) + "kWh - " + status);
        // Assume consumption max is 15 kWh for now
        // Lower consumption is better, so invert the gauge visually
        updateGauge(consumptionGreenArc, consumptionRedArc, 15.0 - value, 15.0);
    }

    private void updateBatteryPanel(double value) {
        String warningText = value < 30 ? "warning level : < 30% (Low)" : "warning level : < 30%";
        batteryLabel.setText("battery level - " + formatWhole(value) + "%\n" + warningText);
        // Battery gauge is out of 100
        updateGauge(batteryGreenArc, batteryRedArc, value, 100.0);
    }

    private void updateGauge(Arc greenArc, Arc redArc, double value, double maxValue) {
        double clampedValue = Math.max(0, Math.min(value, maxValue));
        double greenLength = (clampedValue / maxValue) * 180.0;
        double redLength = 180.0 - greenLength;

        greenArc.setLength(greenLength);
        redArc.setLength(redLength);

        // Make red start where green ends
        redArc.setStartAngle(greenArc.getStartAngle() + greenLength);
    }

    private String getEfficiencyStatus(double value) {
        if (value < 40) {
            return "Low";
        } else if (value < 70) {
            return "Moderate";
        } else {
            return "High";
        }
    }

    private String getGenerationStatus(double value) {
        if (value < 3.0) {
            return "Low";
        } else if (value < 7.0) {
            return "Moderate";
        } else {
            return "High";
        }
    }

    private String getConsumptionStatus(double value) {
        if (value < 5.0) {
            return "Low";
        } else if (value < 10.0) {
            return "Moderate";
        } else {
            return "High";
        }
    }

    private String formatWhole(double value) {
        return String.valueOf((int) Math.round(value));
    }

    private String formatOneDecimal(double value) {
        return String.format("%.1f", value);
    }


    private void initializeChart() {
        // Chart series setup
        VBox.setVgrow(energyChart, Priority.NEVER);
        energyChart.getData().add(totalConsumedSeries);
        energyChart.getData().add(solarConsumedSeries);
        //energyChart.getData().add(gridConsumedSeries);
        xAxis.setTickLabelRotation(0);

        // Choose box listener adding
        showByChoiceBox.getItems().addAll("Hour", "Day");
        showByChoiceBox.setValue("Hour");
        showByChoiceBox.valueProperty().addListener((obs, oldValue, newValue) -> {
            if (newValue != null) {
                isUpdating = true;
                switch (showByChoiceBox.getValue()) {
                    case "Hour":
                        dataCountChoiceBox.getItems().setAll("6 Hours", "12 Hours", "18 Hours");
                        dataCountChoiceBox.setValue("12 Hours");
                        break;
                    case "Day":
                        dataCountChoiceBox.getItems().setAll("7 Days", "14 Days"/*, "21 Days"*/);
                        dataCountChoiceBox.setValue("7 Days");
                        break;
                    /*
                    case "Week":
                        dataCountChoiceBox.getItems().setAll("8 Weeks", "12 Weeks", "16 Weeks");
                        dataCountChoiceBox.setValue("8 Weeks");
                        break;
                    case "Month":
                        dataCountChoiceBox.getItems().setAll("6 Months", "9 Months", "12 Months");
                        dataCountChoiceBox.setValue("6 Months");
                        break;
                     */
                }
                isUpdating = false;
                updateChart();
            }
        });
        dataCountChoiceBox.getItems().addAll("6 Hours", "12 Hours", "18 Hours");
        dataCountChoiceBox.setValue("6 Hours");
        dataCountChoiceBox.valueProperty().addListener((obs, oldValue, newValue) -> {
            if (newValue != null && !isUpdating) {
                updateChart();
            }
        });
        updateChart();
    }

    private void updateChart() {
        // Fetch user details
        User currentUser = Session.getCurrentUser();
        if (currentUser == null) return;

        String showBy = showByChoiceBox.getValue();
        int dataCount = Integer.parseInt(dataCountChoiceBox.getValue().split(" ")[0]);

        // Build data first, then insert all at once
        List<XYChart.Data<String, Number>> totalConsumedList = new ArrayList<>();
        switch (showBy) {
            case "Hour" -> totalConsumedList = EnergyConsumptionHourlyDatabase.getRecent(currentUser.getId(), dataCount);
            case "Day" -> totalConsumedList = EnergyConsumptionDailyDatabase.getRecent(currentUser.getId(), dataCount);
        }
        List<XYChart.Data<String, Number>> solarConsumedList = new ArrayList<>();
        switch (showBy) {
            case "Hour" -> solarConsumedList = BillHourlyDatabase.getRecent(currentUser.getId(), dataCount);
            case "Day" -> solarConsumedList = BillDailyDatabase.getRecent(currentUser.getId(), dataCount);
        }
        List<XYChart.Data<String, Number>> gridConsumedList = new ArrayList<>();
        switch (showBy) {
            case "Hour" -> gridConsumedList = BillHourlyDatabase.getRecent(currentUser.getId(), dataCount);
            case "Day" -> gridConsumedList = BillDailyDatabase.getRecent(currentUser.getId(), dataCount);
        }

        // Max value retrieve from the energy list (Energy always higher than bill)
        double maxValue = totalConsumedList.stream()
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
        totalConsumedSeries.getData().clear();
        totalConsumedSeries.getData().addAll(totalConsumedList);
        solarConsumedSeries.getData().clear();
        solarConsumedSeries.getData().addAll(solarConsumedList);
        gridConsumedSeries.getData().clear();
        gridConsumedSeries.getData().addAll(gridConsumedList);

        // Apply sparse labels by setting real key always, but blank display for skipped ones
        int maxLabels = 6;
        int step = (int) Math.ceil((double) totalConsumedList.size() / maxLabels);

        chartDelayFormatter(step, totalConsumedSeries.getData().size()); // call here
    }

    // Replace Platform.runLater with a scene pulse listener
    private void chartDelayFormatter(int step, int dataCount) {
        AnimationTimer timer = new AnimationTimer() {
            private int frameCount = 0;

            @Override
            public void handle(long now) {
                frameCount++;
                if (frameCount >= 5) { // wait a few frames for layout to settle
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

                    if (totalConsumedSeries.getNode() != null)
                        totalConsumedSeries.getNode().setStyle("-fx-stroke: orangered;");
                    if (solarConsumedSeries.getNode() != null)
                        solarConsumedSeries.getNode().setStyle("-fx-stroke: dodgerblue;");
                    if (gridConsumedSeries.getNode() != null)
                        gridConsumedSeries.getNode().setStyle("-fx-stroke: dodgerblue;");

                    // Dot color
                    for (XYChart.Data<?, ?> data : totalConsumedSeries.getData()) {
                        if (data.getNode() != null)
                            data.getNode().setStyle("-fx-background-color: orangered, white;");
                    }
                    for (XYChart.Data<?, ?> data : solarConsumedSeries.getData()) {
                        if (data.getNode() != null)
                            data.getNode().setStyle("-fx-background-color: dodgerblue, white;");
                    }
                }
            }
        };
        timer.start();
    }
}