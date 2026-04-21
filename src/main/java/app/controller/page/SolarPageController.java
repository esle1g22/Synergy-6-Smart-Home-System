package app.controller.page;

import app.core.Navigator;
import app.core.Session;
import app.database.*;
import app.model.User;
import app.util.Formatter;
import javafx.animation.AnimationTimer;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Arc;
import javafx.scene.text.Text;

import java.util.ArrayList;
import java.util.List;

public class SolarPageController {

    @FXML private VBox pageVBox;

    @FXML private Label gridSolarLabel, solarConsumedLabel, efficiencyLabel, batteryLabel, batteryTitleLabel;
    @FXML private Arc gridSolarGreenArc, gridSolarRedArc, solarConsumedGreenArc, solarConsumedRedArc;
    @FXML private Arc efficiencyGreenArc, efficiencyRedArc, batteryGreenArc, batteryRedArc;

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
        if (Session.getCurrentUser().isSolarImplementation()) {
            updateGridSolarPanel();
            updateSolarConsumptionPanel();
            updateEfficiencyPanel();
            updateBatteryPanel();
            initializeChart();
        } else {
            pageVBox.getChildren().clear();
            pageVBox.setAlignment(Pos.CENTER_LEFT);

            Label label = new Label("Solar Page is not supported since no solar system implemented. Please proceed to Solar Setting Page for further action.");
            label.setStyle("-fx-font-size: 12px; -fx-font-weight: bold;");
            label.setWrapText(true);
            Button navigateButton = new Button("Solar Setting Page");
            navigateButton.setOnAction(e -> {
                try {
                    Navigator.goTo("solarsetting", false);
                } catch (Exception ex) {
                    System.err.println("Unable to redirect : " + ex.getMessage());
                }
            });
            navigateButton.setStyle("-fx-background-color: #cca881; -fx-font-size: 12px; -fx-background-radius: 12;  -fx-text-fill: white;");

            pageVBox.getChildren().add(label);
            pageVBox.getChildren().add(navigateButton);
        }
    }

    private void updateGridSolarPanel() {
        double solarPowerConsumed = Double.parseDouble(SolarConsumptionHourlyDatabase.getRecent(Session.getCurrentUser().getId(), 1).getFirst().getYValue().toString());
        double gridPowerConsumed = Double.parseDouble(EnergyConsumptionHourlyDatabase.getRecent(Session.getCurrentUser().getId(), 1).getFirst().getYValue().toString()) - solarPowerConsumed;
        double redArcPercent = (solarPowerConsumed + gridPowerConsumed != 0) ? gridPowerConsumed / (solarPowerConsumed + gridPowerConsumed) * 100 : 0;
        gridSolarLabel.setText("Grid Used : " + String.format("%.0f", redArcPercent) + "%");
        updateGauge(gridSolarGreenArc, gridSolarRedArc, redArcPercent);
    }

    private void updateSolarConsumptionPanel() {
        double totalConsumed = Double.parseDouble(EnergyConsumptionHourlyDatabase.getRecent(Session.getCurrentUser().getId(), 1).getFirst().getYValue().toString());
        double solarProduction = SolarProductionDatabase.getLatest(Session.getCurrentUser().getId());
        double redArcPercent = (solarProduction != 0) ? Math.min(100.0, (totalConsumed / solarProduction) * 100.0) : 100.0;
        solarConsumedLabel.setText(String.format("%.1f", totalConsumed) + "kWh (" + String.format("%.0f", redArcPercent) + "%)");
        updateGauge(solarConsumedGreenArc, solarConsumedRedArc, redArcPercent);
    }

    private void updateEfficiencyPanel() {
        double solarProduction = SolarProductionDatabase.getLatest(Session.getCurrentUser().getId());
        double solarSystemSize = Session.getCurrentUser().getSolarSize();
        double greenArcPercent = (solarSystemSize != 0 ) ? Math.min(100.0, (solarProduction / solarSystemSize) * 100) : 0;
        efficiencyLabel.setText("Produced : " + String.format("%.1f", solarProduction) + "kWh (" + String.format("%.0f", greenArcPercent) + "%)");
        updateGauge(efficiencyRedArc, efficiencyGreenArc, greenArcPercent);
    }

    private void updateBatteryPanel() {
        if (Session.getCurrentUser().isBatteryImplementation()) {
            double batteryRemain = Session.getCurrentUser().getBatteryRemain();
            double batteryCapacity = Session.getCurrentUser().getBatterySize();
            double greenArcPercent = batteryCapacity != 0 ? Math.min(100.0, batteryRemain / batteryCapacity) * 100 : 0;
            batteryLabel.setText("Remain : " + String.format("%.1f", batteryRemain) + "kWh (" + String.format("%.0f", greenArcPercent) + "%)");
            updateGauge(batteryRedArc, batteryGreenArc, greenArcPercent);
        } else {
            updateGauge(batteryRedArc, batteryGreenArc, 0);
            batteryRedArc.setStroke(Color.GRAY);
            batteryTitleLabel.setText("No Battery Available");
            batteryLabel.setText("Remain : N/A");
        }
    }

    private void updateGauge(Arc greenArc, Arc redArc, double value) {
        double greenLength = 180.0;
        double redLength = 180.0 * (value / 100);

        greenArc.setLength(greenLength);
        redArc.setLength(-redLength);

        // Make red start where green ends
        redArc.setStartAngle(greenArc.getStartAngle() + greenLength);
    }

    private void initializeChart() {
        // Chart series setup
        VBox.setVgrow(energyChart, Priority.NEVER);
        energyChart.getData().add(solarConsumedSeries);
        energyChart.getData().add(gridConsumedSeries);
        energyChart.getData().add(totalConsumedSeries);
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
                        dataCountChoiceBox.getItems().setAll("7 Days", "14 Days");
                        dataCountChoiceBox.setValue("7 Days");
                        break;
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
            case "Hour" -> solarConsumedList = SolarConsumptionHourlyDatabase.getRecent(currentUser.getId(), dataCount);
            case "Day" -> solarConsumedList = SolarConsumptionDailyDatabase.getRecent(currentUser.getId(), dataCount);
        }
        List<XYChart.Data<String, Number>> gridConsumedList = subtractLists(totalConsumedList, solarConsumedList);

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
        solarConsumedSeries.getData().clear();
        solarConsumedSeries.getData().addAll(solarConsumedList);
        gridConsumedSeries.getData().clear();
        gridConsumedSeries.getData().addAll(gridConsumedList);
        totalConsumedSeries.getData().clear();
        totalConsumedSeries.getData().addAll(totalConsumedList);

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

                    if (solarConsumedSeries.getNode() != null)
                        solarConsumedSeries.getNode().setStyle("-fx-stroke: green;");
                    if (gridConsumedSeries.getNode() != null)
                        gridConsumedSeries.getNode().setStyle("-fx-stroke: orangered;");
                    if (totalConsumedSeries.getNode() != null)
                        totalConsumedSeries.getNode().setStyle("-fx-stroke: dodgerblue;");

                    // Dot color
                    for (XYChart.Data<?, ?> data : solarConsumedSeries.getData()) {
                        if (data.getNode() != null)
                            data.getNode().setStyle("-fx-background-color: green, white;");

                    }
                    for (XYChart.Data<?, ?> data : gridConsumedSeries.getData()) {
                        if (data.getNode() != null)
                            data.getNode().setStyle("-fx-background-color: orangered, white;");
                    }
                    for (XYChart.Data<?, ?> data : totalConsumedSeries.getData()) {
                        if (data.getNode() != null)
                            data.getNode().setStyle("-fx-background-color: dodgerblue, white;");
                    }
                }
            }
        };
        timer.start();
    }

    public static List<XYChart.Data<String, Number>> subtractLists(
            List<XYChart.Data<String, Number>> list1,
            List<XYChart.Data<String, Number>> list2) {

        List<XYChart.Data<String, Number>> result = new ArrayList<>();

        int size = Math.min(list1.size(), list2.size());

        for (int i = 0; i < size; i++) {
            String xValue = list1.get(i).getXValue();

            double value1 = list1.get(i).getYValue().doubleValue();
            double value2 = list2.get(i).getYValue().doubleValue();

            double difference = value1 - value2;

            result.add(new XYChart.Data<>(xValue, difference));
        }

        return result;
    }
}