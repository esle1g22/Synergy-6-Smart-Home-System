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
    public void initialize() {
        System.out.println("SolarPageController initialized");
        setupText();
        setupContributionBar(89, 11);
        setupChoiceBoxes();
        setupChart();
    }

    private void setupText() {
        efficiencyLabel.setText("solar panel efficiency\n88% - High");
        generationLabel.setText("solar power generation\n8.8kW - Moderate");
        consumptionLabel.setText("energy consumption\n10kWh - Low");
        batteryLabel.setText("battery level - 72%\nwarning level : < 30%");
    }

    private void setupChoiceBoxes() {
        showByChoiceBox.getItems().clear();
        showByChoiceBox.getItems().addAll("Day", "Week", "Month");
        //showByChoiceBox.setItems(FXCollections.observableArrayList("Day", "Week", "Month"));
        showByChoiceBox.setValue("Day");

        updateDataCountOptions("Day");

        showByChoiceBox.getSelectionModel().selectedItemProperty().addListener((obs, oldValue, newValue) -> {
            if (newValue != null) {
                System.out.println("Show By changed to: " + newValue);
                updateDataCountOptions(newValue);
                refreshChart();
            }
        });

        dataCountChoiceBox.getSelectionModel().selectedItemProperty().addListener((obs, oldValue, newValue) -> {
            if (newValue != null) {
                System.out.println("Data Count changed to: " + newValue);
                refreshChart();
            }
        });

//        showByChoiceBox.setOnAction(event -> {
//            String selectedMode = showByChoiceBox.getValue();
//            updateDataCountOptions(selectedMode); // resets to lowest value automatically
//            refreshChart();
//        });

        showByChoiceBox.toFront();
        dataCountChoiceBox.toFront();

        refreshChart();
        //dataCountChoiceBox.setOnAction(event -> refreshChart());
    }

    private void updateDataCountOptions(String mode) {
        dataCountChoiceBox.getItems().clear();

        switch (mode) {
            case "Day":
                dataCountChoiceBox.getItems().addAll(6, 12, 24);
                break;
            case "Week":
                dataCountChoiceBox.getItems().addAll(5, 7);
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

//    private void updateDataCountOptions(String mode) {
//        if (mode == null) {
//            return;
//        }
//
//        switch (mode) {
//            case "Day" -> dataCountChoiceBox.setItems(FXCollections.observableArrayList(6, 12, 24));
//            case "Week" -> dataCountChoiceBox.setItems(FXCollections.observableArrayList(5, 7));
//            case "Month" -> dataCountChoiceBox.setItems(FXCollections.observableArrayList(4, 6, 12));
//            default -> dataCountChoiceBox.setItems(FXCollections.observableArrayList(6));
//        }
//
//        // Automatically choose the lowest value whenever "Show By" changes
//        if (!dataCountChoiceBox.getItems().isEmpty()) {
//            dataCountChoiceBox.setValue(dataCountChoiceBox.getItems().get(0));
//        }
//    }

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
                    labels.addAll(List.of("00:00", "02:00", "04:00", "06:00", "08:00", "10:00",
                            "12:00", "14:00", "16:00", "18:00", "20:00", "22:00"));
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
                    double[] data = {0.0, 0.0, 0.0, 0.0, 0.1, 0.2, 0.8, 1.6, 2.8, 4.1, 5.7, 7.0,
                            8.2, 8.8, 8.1, 7.1, 5.6, 3.9, 2.2, 1.0, 0.3, 0.1, 0.0, 0.0};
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
                    double[] data = {2.6, 2.4, 2.3, 2.4, 2.5, 2.7, 3.0, 3.4, 3.9, 4.5, 5.0, 5.5,
                            5.9, 6.2, 6.5, 6.3, 6.0, 5.7, 5.1, 4.7, 4.1, 3.6, 3.1, 2.8};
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

//package app.controller.page;
//
//import javafx.collections.FXCollections;
//import javafx.fxml.FXML;
//import javafx.scene.chart.CategoryAxis;
//import javafx.scene.chart.LineChart;
//import javafx.scene.chart.NumberAxis;
//import javafx.scene.chart.XYChart;
//import javafx.scene.control.ChoiceBox;
//import javafx.scene.control.Label;
//import javafx.scene.layout.Pane;
//
//public class SolarPageController {
//
//    @FXML
//    private Label efficiencyLabel;
//
//    @FXML
//    private Label generationLabel;
//
//    @FXML
//    private Label consumptionLabel;
//
//    @FXML
//    private Label batteryLabel;
//
//    @FXML
//    private ChoiceBox<String> showByChoiceBox;
//
//    @FXML
//    private ChoiceBox<Integer> dataCountChoiceBox;
//
//    @FXML
//    private Pane solarContributionPane;
//
//    @FXML
//    private Pane gridContributionPane;
//
//    @FXML
//    private Label solarContributionLabel;
//
//    @FXML
//    private Label gridContributionLabel;
//
//    @FXML
//    private LineChart<String, Number> solarChart;
//
//    @FXML
//    private CategoryAxis xAxis;
//
//    @FXML
//    private NumberAxis yAxis;
//
//    @FXML
//    public void initialize() {
//        setupText();
//        setupChoiceBoxes();
//        setupContributionBar(89, 11);
//        setupChart();
//    }
//
//    private void setupText() {
//        efficiencyLabel.setText("solar panel efficiency\n88% - High");
//        generationLabel.setText("solar power generation\n8.8kW - Moderate");
//        consumptionLabel.setText("energy consumption\n10kWh - Low");
//        batteryLabel.setText("battery level - 72%\nwarning level : < 30%");
//    }
//
//    private void setupChoiceBoxes() {
//        showByChoiceBox.setItems(FXCollections.observableArrayList("Day", "Week", "Month"));
//        showByChoiceBox.setValue("Day");
//
//        dataCountChoiceBox.setItems(FXCollections.observableArrayList(7, 14, 30));
//        dataCountChoiceBox.setValue(7);
//
//        showByChoiceBox.setOnAction(event -> refreshChart());
//        dataCountChoiceBox.setOnAction(event -> refreshChart());
//    }
//
//    private void setupContributionBar(double solarPercent, double gridPercent) {
//        double totalWidth = 260.0;
//
//        double solarWidth = totalWidth * (solarPercent / 100.0);
//        double gridWidth = totalWidth * (gridPercent / 100.0);
//
//        solarContributionPane.setPrefWidth(solarWidth);
//        gridContributionPane.setLayoutX(solarWidth);
//        gridContributionPane.setPrefWidth(gridWidth);
//
//        solarContributionLabel.setText((int) solarPercent + "%");
//        gridContributionLabel.setText((int) gridPercent + "%");
//
//        solarContributionLabel.setLayoutX(Math.max(8, (solarWidth / 2) - 10));
//        gridContributionLabel.setLayoutX(solarWidth + Math.max(5, (gridWidth / 2) - 10));
//    }
//
//    private void setupChart() {
//        solarChart.setTitle("");
//        solarChart.setLegendVisible(true);
//        solarChart.setAnimated(false);
//        solarChart.setCreateSymbols(true);
//        refreshChart();
//    }
//
//    private void refreshChart() {
//        String mode = showByChoiceBox.getValue();
//        Integer count = dataCountChoiceBox.getValue();
//
//        solarChart.getData().clear();
//
//        XYChart.Series<String, Number> solarProductionSeries = new XYChart.Series<>();
//        solarProductionSeries.setName("Solar Panel Production (kWh)");
//
//        XYChart.Series<String, Number> totalConsumedSeries = new XYChart.Series<>();
//        totalConsumedSeries.setName("Total Consumed (kWh)");
//
//        XYChart.Series<String, Number> gridUsedSeries = new XYChart.Series<>();
//        gridUsedSeries.setName("Grid Energy Used (kWh)");
//
//        if ("Day".equals(mode)) {
//            String[] labels = {"1 Nov", "2 Nov", "3 Nov", "4 Nov", "5 Nov", "6 Nov", "7 Nov"};
//            double[] solar = {14, 16, 13, 14, 14, 15, 11};
//            double[] consumed = {12, 11, 15, 14, 9, 10, 14};
//            double[] grid = {2, 5, 3, 1, 0, 0, 4};
//
//            addData(labels, solar, consumed, grid,
//                    solarProductionSeries, totalConsumedSeries, gridUsedSeries, count);
//        } else if ("Week".equals(mode)) {
//            String[] labels = {"W1", "W2", "W3", "W4"};
//            double[] solar = {78, 82, 75, 88};
//            double[] consumed = {71, 74, 77, 80};
//            double[] grid = {10, 8, 12, 6};
//
//            addData(labels, solar, consumed, grid,
//                    solarProductionSeries, totalConsumedSeries, gridUsedSeries, Math.min(count, 4));
//
//            yAxis.setAutoRanging(true);
//        } else {
//            String[] labels = {"Jan", "Feb", "Mar", "Apr", "May", "Jun"};
//            double[] solar = {310, 295, 330, 350, 340, 360};
//            double[] consumed = {280, 270, 300, 310, 305, 320};
//            double[] grid = {35, 28, 30, 20, 22, 18};
//
//            addData(labels, solar, consumed, grid,
//                    solarProductionSeries, totalConsumedSeries, gridUsedSeries, Math.min(count, 6));
//
//            yAxis.setAutoRanging(true);
//        }
//
//        if ("Day".equals(mode)) {
//            yAxis.setAutoRanging(false);
//            yAxis.setLowerBound(0);
//            yAxis.setUpperBound(20);
//            yAxis.setTickUnit(2);
//        }
//
//        solarChart.getData().addAll(solarProductionSeries, totalConsumedSeries, gridUsedSeries);
//    }
//
//    private void addData(String[] labels,
//                         double[] solar,
//                         double[] consumed,
//                         double[] grid,
//                         XYChart.Series<String, Number> solarSeries,
//                         XYChart.Series<String, Number> consumedSeries,
//                         XYChart.Series<String, Number> gridSeries,
//                         int limit) {
//
//        int actualLimit = Math.min(limit, labels.length);
//
//        for (int i = 0; i < actualLimit; i++) {
//            solarSeries.getData().add(new XYChart.Data<>(labels[i], solar[i]));
//            consumedSeries.getData().add(new XYChart.Data<>(labels[i], consumed[i]));
//            gridSeries.getData().add(new XYChart.Data<>(labels[i], grid[i]));
//        }
//    }
//}