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
        setupText();
        setupChoiceBoxes();
        setupContributionBar(89, 11);
        setupChart();
    }

    private void setupText() {
        efficiencyLabel.setText("solar panel efficiency\n88% - High");
        generationLabel.setText("solar power generation\n8.8kW - Moderate");
        consumptionLabel.setText("energy consumption\n10kWh - Low");
        batteryLabel.setText("battery level - 72%\nwarning level : < 30%");
    }

    private void setupChoiceBoxes() {
        showByChoiceBox.setItems(FXCollections.observableArrayList("Day", "Week", "Month"));
        showByChoiceBox.setValue("Day");

        dataCountChoiceBox.setItems(FXCollections.observableArrayList(7, 14, 30));
        dataCountChoiceBox.setValue(7);

        showByChoiceBox.setOnAction(event -> refreshChart());
        dataCountChoiceBox.setOnAction(event -> refreshChart());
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

//    private void setupChart() {
//        solarChart.setTitle("");
//        refreshChart();
//    }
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

        solarChart.getData().clear();

        XYChart.Series<String, Number> solarProductionSeries = new XYChart.Series<>();
        solarProductionSeries.setName("Solar Panel Production (kWh)");

        XYChart.Series<String, Number> totalConsumedSeries = new XYChart.Series<>();
        totalConsumedSeries.setName("Total Consumed (kWh)");

        XYChart.Series<String, Number> gridUsedSeries = new XYChart.Series<>();
        gridUsedSeries.setName("Grid Energy Used (kWh)");

        if ("Day".equals(mode)) {
            String[] labels = {"1 Nov", "2 Nov", "3 Nov", "4 Nov", "5 Nov", "6 Nov", "7 Nov"};
            double[] solar = {14, 16, 13, 14, 14, 15, 11};
            double[] consumed = {12, 11, 15, 14, 9, 10, 14};
            double[] grid = {2, 5, 3, 1, 0, 0, 4};

            addData(labels, solar, consumed, grid,
                    solarProductionSeries, totalConsumedSeries, gridUsedSeries, count);
        } else if ("Week".equals(mode)) {
            String[] labels = {"W1", "W2", "W3", "W4"};
            double[] solar = {78, 82, 75, 88};
            double[] consumed = {71, 74, 77, 80};
            double[] grid = {10, 8, 12, 6};

            addData(labels, solar, consumed, grid,
                    solarProductionSeries, totalConsumedSeries, gridUsedSeries, Math.min(count, 4));

            yAxis.setAutoRanging(true);
        } else {
            String[] labels = {"Jan", "Feb", "Mar", "Apr", "May", "Jun"};
            double[] solar = {310, 295, 330, 350, 340, 360};
            double[] consumed = {280, 270, 300, 310, 305, 320};
            double[] grid = {35, 28, 30, 20, 22, 18};

            addData(labels, solar, consumed, grid,
                    solarProductionSeries, totalConsumedSeries, gridUsedSeries, Math.min(count, 6));

            yAxis.setAutoRanging(true);
        }

        if ("Day".equals(mode)) {
            yAxis.setAutoRanging(false);
            yAxis.setLowerBound(0);
            yAxis.setUpperBound(20);
            yAxis.setTickUnit(2);
        }

        solarChart.getData().addAll(solarProductionSeries, totalConsumedSeries, gridUsedSeries);
    }

    private void addData(String[] labels,
                         double[] solar,
                         double[] consumed,
                         double[] grid,
                         XYChart.Series<String, Number> solarSeries,
                         XYChart.Series<String, Number> consumedSeries,
                         XYChart.Series<String, Number> gridSeries,
                         int limit) {

        int actualLimit = Math.min(limit, labels.length);

        for (int i = 0; i < actualLimit; i++) {
            solarSeries.getData().add(new XYChart.Data<>(labels[i], solar[i]));
            consumedSeries.getData().add(new XYChart.Data<>(labels[i], consumed[i]));
            gridSeries.getData().add(new XYChart.Data<>(labels[i], grid[i]));
        }
    }
}