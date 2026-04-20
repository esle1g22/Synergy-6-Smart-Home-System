package app.controller.page;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Arc;

import java.util.ArrayList;
import java.util.List;

public class SolarPageController {

    @FXML
    private Label efficiencyLabel;

    @FXML
    private Label generationLabel;

    @FXML
    private Label consumptionLabel;

    @FXML
    private Label batteryLabel;

    @FXML
    private ChoiceBox<String> showByChoiceBox;

    @FXML
    private ChoiceBox<Integer> dataCountChoiceBox;

    @FXML
    private Pane solarContributionPane;

    @FXML
    private Pane gridContributionPane;

    @FXML
    private Label solarContributionLabel;

    @FXML
    private Label gridContributionLabel;

    @FXML
    private LineChart<String, Number> solarChart;

    @FXML
    private CategoryAxis xAxis;

    @FXML
    private NumberAxis yAxis;

    @FXML
    private Arc efficiencyGreenArc;

    @FXML
    private Arc efficiencyRedArc;

    @FXML
    private Arc generationGreenArc;

    @FXML
    private Arc generationRedArc;

    @FXML
    private Arc consumptionGreenArc;

    @FXML
    private Arc consumptionRedArc;

    @FXML
    private Arc batteryGreenArc;

    @FXML
    private Arc batteryRedArc;


    @FXML
    public void initialize() {
        loadDummyCardData();
        setupContributionBar(89, 11);
        setupChoiceBoxes();
        setupChart();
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
        efficiencyLabel.setText("solar panel efficiency\n" + formatWhole(value) + "% - " + status);
        // Efficiency gauge is out of 100
        updateGauge(efficiencyGreenArc, efficiencyRedArc, value, 100.0);
    }

    private void updateGenerationPanel(double value) {
        String status = getGenerationStatus(value);
        generationLabel.setText("solar power generation\n" + formatOneDecimal(value) + "kW - " + status);
        // Assume generation max is 10 kW for now
        updateGauge(generationGreenArc, generationRedArc, value, 10.0);
    }

    private void updateConsumptionPanel(double value) {
        String status = getConsumptionStatus(value);
        consumptionLabel.setText("energy consumption\n" + formatOneDecimal(value) + "kWh - " + status);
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

    private void setupChoiceBoxes() {
        showByChoiceBox.getItems().clear();
        showByChoiceBox.getItems().addAll("Day", "Week", "Month");
        showByChoiceBox.setValue("Day");

        updateDataCountOptions("Day");

        showByChoiceBox.getSelectionModel().selectedItemProperty().addListener((obs, oldValue, newValue) -> {
            if (newValue != null) {
                //System.out.println("Show By changed to: " + newValue);
                updateDataCountOptions(newValue);
                refreshChart();
            }
        });

        dataCountChoiceBox.getSelectionModel().selectedItemProperty().addListener((obs, oldValue, newValue) -> {
            if (newValue != null) {
                //System.out.println("Data Count changed to: " + newValue);
                refreshChart();
            }
        });

        showByChoiceBox.toFront();
        dataCountChoiceBox.toFront();

        refreshChart();
    }

    private void updateDataCountOptions(String mode) {
        dataCountChoiceBox.getItems().clear();

        switch (mode) {
            case "Day":
                dataCountChoiceBox.getItems().addAll(6, 12, 24);
                break;
            case "Week":
                dataCountChoiceBox.getItems().addAll(5, 7, 9);
                break;
            case "Month":
                dataCountChoiceBox.getItems().addAll(4, 6, 12);
                break;
            default:
                dataCountChoiceBox.getItems().addAll(6);
                break;
        }

        dataCountChoiceBox.getSelectionModel().selectFirst();
    }

    private void setupContributionBar(double solarPercent, double gridPercent) {
        double totalWidth = 260.0;

        double solarWidth = totalWidth * (solarPercent / 100.0);
        double gridWidth = totalWidth * (gridPercent / 100.0);

        solarContributionPane.setPrefWidth(solarWidth);
        gridContributionPane.setLayoutX(solarWidth);
        gridContributionPane.setPrefWidth(gridWidth);

        solarContributionLabel.setText((int) solarPercent + "%");
        gridContributionLabel.setText((int) gridPercent + "%");

        solarContributionLabel.setLayoutX(Math.max(8, (solarWidth / 2) - 10));
        gridContributionLabel.setLayoutX(solarWidth + Math.max(5, (gridWidth / 2) - 10));
    }

    private void setupChart() {
        solarChart.setTitle("");
        solarChart.setLegendVisible(true);
        solarChart.setAnimated(false);
        solarChart.setCreateSymbols(true);
        refreshChart();
    }

    private void refreshChart() {
        String mode = showByChoiceBox.getValue();
        Integer count = dataCountChoiceBox.getValue();

        if (mode == null || count == null) {
            return;
        }

        solarChart.getData().clear();

        XYChart.Series<String, Number> solarProductionSeries = new XYChart.Series<>();
        solarProductionSeries.setName("Solar Production");

        XYChart.Series<String, Number> totalConsumedSeries = new XYChart.Series<>();
        totalConsumedSeries.setName("Total Consumed");

        XYChart.Series<String, Number> gridUsedSeries = new XYChart.Series<>();
        gridUsedSeries.setName("Grid Energy Used");

        List<String> labels = buildLabels(mode, count);
        List<Double> solarValues = buildSolarValues(mode, count);
        List<Double> consumedValues = buildConsumedValues(mode, count);
        List<Double> gridValues = buildGridValues(solarValues, consumedValues);

        for (int i = 0; i < labels.size(); i++) {
            solarProductionSeries.getData().add(new XYChart.Data<>(labels.get(i), solarValues.get(i)));
            totalConsumedSeries.getData().add(new XYChart.Data<>(labels.get(i), consumedValues.get(i)));
            gridUsedSeries.getData().add(new XYChart.Data<>(labels.get(i), gridValues.get(i)));
        }

        configureYAxis(solarValues, consumedValues, gridValues);

        solarChart.getData().addAll(solarProductionSeries, totalConsumedSeries, gridUsedSeries);
    }

    private List<String> buildLabels(String mode, int count) {
        List<String> labels = new ArrayList<>();

        switch (mode) {
            case "Day" -> {
                if (count == 6) {
                    labels.addAll(List.of("06:00", "10:00", "14:00", "18:00", "20:00", "22:00"));
                } else if (count == 12) {
                    labels.addAll(List.of(
                            "00:00", "02:00", "04:00", "06:00", "08:00", "10:00",
                            "12:00", "14:00", "16:00", "18:00", "20:00", "22:00"
                    ));
                } else {
                    for (int i = 0; i < 24; i++) {
                        labels.add(String.format("%02d:00", i));
                    }
                }
            }

            case "Week" -> {
                if (count == 5) {
                    labels.addAll(List.of("Mon", "Tue", "Wed", "Thu", "Fri"));
                } else {
                    labels.addAll(List.of("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"));
                }
            }

            case "Month" -> {
                List<String> months = List.of("Jan", "Feb", "Mar", "Apr", "May", "Jun",
                        "Jul", "Aug", "Sep", "Oct", "Nov", "Dec");

                for (int i = 0; i < count && i < months.size(); i++) {
                    labels.add(months.get(i));
                }
            }
        }

        return labels;
    }

    private List<Double> buildSolarValues(String mode, int count) {
        List<Double> values = new ArrayList<>();

        switch (mode) {
            case "Day" -> {
                if (count == 6) {
                    values.addAll(List.of(1.5, 4.2, 8.8, 6.1, 2.8, 0.8));
                } else if (count == 12) {
                    values.addAll(List.of(0.0, 0.0, 0.1, 0.8, 2.3, 4.2, 6.5, 8.8, 7.2, 5.0, 2.0, 0.5));
                } else {
                    double[] data = {
                            0.0, 0.0, 0.0, 0.0, 0.1, 0.2, 0.8, 1.6, 2.8, 4.1, 5.7, 7.0,
                            8.2, 8.8, 8.1, 7.1, 5.6, 3.9, 2.2, 1.0, 0.3, 0.1, 0.0, 0.0
                    };
                    for (double v : data) {
                        values.add(v);
                    }
                }
            }

            case "Week" -> {
                if (count == 5) {
                    values.addAll(List.of(7.2, 8.1, 8.8, 7.5, 6.9));
                } else {
                    values.addAll(List.of(7.2, 8.1, 8.8, 7.5, 6.9, 5.5, 4.8));
                }
            }

            case "Month" -> {
                List<Double> monthValues = List.of(210.0, 225.0, 250.0, 270.0, 265.0, 280.0,
                        290.0, 275.0, 255.0, 240.0, 220.0, 205.0);

                for (int i = 0; i < count && i < monthValues.size(); i++) {
                    values.add(monthValues.get(i));
                }
            }
        }

        return values;
    }

    private List<Double> buildConsumedValues(String mode, int count) {
        List<Double> values = new ArrayList<>();

        switch (mode) {
            case "Day" -> {
                if (count == 6) {
                    values.addAll(List.of(3.8, 5.0, 6.4, 5.9, 4.6, 3.9));
                } else if (count == 12) {
                    values.addAll(List.of(2.8, 2.6, 2.5, 2.8, 3.2, 4.0, 4.8, 5.6, 6.4, 5.9, 5.0, 4.2));
                } else {
                    double[] data = {
                            2.6, 2.4, 2.3, 2.4, 2.5, 2.7, 3.0, 3.4, 3.9, 4.5, 5.0, 5.5,
                            5.9, 6.2, 6.5, 6.3, 6.0, 5.7, 5.1, 4.7, 4.1, 3.6, 3.1, 2.8
                    };
                    for (double v : data) {
                        values.add(v);
                    }
                }
            }

            case "Week" -> {
                if (count == 5) {
                    values.addAll(List.of(8.9, 9.5, 10.0, 9.2, 8.7));
                } else {
                    values.addAll(List.of(8.9, 9.5, 10.0, 9.2, 8.7, 9.8, 10.4));
                }
            }

            case "Month" -> {
                List<Double> monthValues = List.of(250.0, 255.0, 262.0, 270.0, 278.0, 285.0,
                        292.0, 288.0, 280.0, 272.0, 260.0, 252.0);

                for (int i = 0; i < count && i < monthValues.size(); i++) {
                    values.add(monthValues.get(i));
                }
            }
        }

        return values;
    }

    private List<Double> buildGridValues(List<Double> solarValues, List<Double> consumedValues) {
        List<Double> values = new ArrayList<>();

        for (int i = 0; i < solarValues.size(); i++) {
            double solar = solarValues.get(i);
            double consumed = consumedValues.get(i);

            double grid = Math.max(consumed - (solar * 0.75), 0.0);
            values.add(roundToOneDecimal(grid));
        }

        return values;
    }

    private void configureYAxis(List<Double> solarValues, List<Double> consumedValues, List<Double> gridValues) {
        double max = 0.0;

        for (double v : solarValues) {
            max = Math.max(max, v);
        }
        for (double v : consumedValues) {
            max = Math.max(max, v);
        }
        for (double v : gridValues) {
            max = Math.max(max, v);
        }

        double upperBound = Math.ceil((max + 2) / 5.0) * 5.0;
        if (upperBound < 10) {
            upperBound = 10;
        }

        yAxis.setAutoRanging(false);
        yAxis.setLowerBound(0);
        yAxis.setUpperBound(upperBound);
        yAxis.setTickUnit(upperBound / 5.0);
    }

    private double roundToOneDecimal(double value) {
        return Math.round(value * 10.0) / 10.0;
    }
}