package app.controller.page;

import app.core.Session;
import javafx.animation.PauseTransition;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.util.Duration;
import app.database.SuggestionDatabase;
import app.database.DailySummaryDatabase;
import app.model.User;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import app.database.EnergyUseOverviewDatabase;
import app.database.BillImpactDatabase;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.XYChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.control.ChoiceBox;

public class StatisticsPageController {

    // ===== Suggestions =====
    @FXML private AnchorPane suggestionPane1;
    @FXML private HBox buttonBox1;
    @FXML private Label successLabel1;

    @FXML private AnchorPane suggestionPane2;
    @FXML private HBox buttonBox2;
    @FXML private Label successLabel2;

    private final List<SuggestionDatabase.Suggestion> suggestionQueue = new ArrayList<>();

    // ===== Daily Summary =====
    @FXML private GridPane summaryGrid;
    @FXML private Label totalEnergyLabel;
    @FXML private Label desc1;
    @FXML private Label desc2;
    @FXML private Label desc3;
    @FXML private Label descOther;
    @FXML private Label energy1;
    @FXML private Label energy2;
    @FXML private Label energy3;
    @FXML private Label energy4;
    @FXML private Label energy5;

    @FXML private BarChart<String, Number> energyChart;
    @FXML private CategoryAxis xAxis;
    @FXML private NumberAxis yAxis;

    @FXML private ChoiceBox<String> showByChoice;
    @FXML private ChoiceBox<Integer> dataCountChoice;

    // ----------------------------
    @FXML
    public void initialize() {
        successLabel1.setVisible(false);
        successLabel2.setVisible(false);

        // Load unviewed suggestions
        User currentUser = Session.getCurrentUser();
        if (currentUser != null) {
            suggestionQueue.addAll(
                    SuggestionDatabase.getUnviewedByUserId(currentUser.getId())
            );
        }
        refreshSuggestions();

        // Load daily summary for logged-in user from session
        loadDailySummary();
        // === Setup chart ===
        setupChoiceBoxes();
        if (currentUser != null) {
            loadEnergyBillChart(currentUser.getId());
        }
    }
    private void setupChoiceBoxes() {
        showByChoice.getItems().addAll("Daily", "Weekly", "Monthly");
        showByChoice.setValue("Daily");

        dataCountChoice.getItems().addAll(5, 10, 15, 20);
        dataCountChoice.setValue(10);

        showByChoice.getSelectionModel().selectedItemProperty().addListener((obs, oldV, newV) -> {
            User u = Session.getCurrentUser();
            if (u != null) loadEnergyBillChart(u.getId());
        });

        dataCountChoice.getSelectionModel().selectedItemProperty().addListener((obs, oldV, newV) -> {
            User u = Session.getCurrentUser();
            if (u != null) loadEnergyBillChart(u.getId());
        });
    }

    private void loadEnergyBillChart(int userId) {
        List<EnergyData> dataList = fetchEnergyData(userId);

        XYChart.Series<String, Number> energySeries = new XYChart.Series<>();
        energySeries.setName("Energy Use (Cost)");

        XYChart.Series<String, Number> billSeries = new XYChart.Series<>();
        billSeries.setName("Current Bill (RM)");

        int maxCount = Math.min(dataCountChoice.getValue(), dataList.size());

        double maxEnergy = 0;
        double maxBill = 0;

        DateTimeFormatter shortDateFormat = DateTimeFormatter.ofPattern("dd MMM"); // short label

        for (int i = 0; i < maxCount; i++) {
            EnergyData data = dataList.get(i);
            String label = data.getStartDate().format(shortDateFormat); // short form
            energySeries.getData().add(new XYChart.Data<>(label, data.getSolarCost()));
            billSeries.getData().add(new XYChart.Data<>(label, data.getCurrentBill()));

            if (data.getSolarCost() > maxEnergy) maxEnergy = data.getSolarCost();
            if (data.getCurrentBill() > maxBill) maxBill = data.getCurrentBill();
        }

        energyChart.getData().clear();
        energyChart.getData().addAll(energySeries, billSeries);

        xAxis.setTickLabelRotation(45);
        energyChart.setCategoryGap(20);
        energyChart.setBarGap(5);

        double upper = Math.max(maxEnergy, maxBill) * 1.2;
        yAxis.setAutoRanging(false);
        yAxis.setLowerBound(0);
        yAxis.setUpperBound(upper);
        yAxis.setTickUnit(upper / 5);
    }

    private List<EnergyData> fetchEnergyData(int userId) {
        List<EnergyData> list = new ArrayList<>();
        try {
            // Assuming you have a way to get number of records
            int count = dataCountChoice.getValue();

            for (int i = 0; i < count; i++) {
                double solarCost = EnergyUseOverviewDatabase.getWeeklyCost(userId); // you can also implement daily fetching
                double currentBill = BillImpactDatabase.calculateImpact(userId); // or get latest
                LocalDate startDate = LocalDate.now().minusDays(count - i);
                LocalDate endDate = startDate;

                list.add(new EnergyData(startDate, endDate, solarCost, currentBill));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    // ================= EnergyData Model =================
    public static class EnergyData {
        private LocalDate startDate;
        private LocalDate endDate;
        private double solarCost;
        private double currentBill;

        public EnergyData(LocalDate startDate, LocalDate endDate, double solarCost, double currentBill) {
            this.startDate = startDate;
            this.endDate = endDate;
            this.solarCost = solarCost;
            this.currentBill = currentBill;
        }

        public LocalDate getStartDate() { return startDate; }
        public LocalDate getEndDate() { return endDate; }
        public double getSolarCost() { return solarCost; }
        public double getCurrentBill() { return currentBill; }
    }

    private void refreshSuggestions() {
        if (!suggestionQueue.isEmpty()) {
            SuggestionDatabase.Suggestion s1 = suggestionQueue.get(0);
            ((Label) suggestionPane1.getChildren().get(0)).setText(s1.getMessage());
            suggestionPane1.setVisible(true);
            suggestionPane1.setManaged(true);
            buttonBox1.setVisible(true);
            buttonBox1.setManaged(true);
            successLabel1.setVisible(false);
        } else {
            suggestionPane1.setVisible(false);
            suggestionPane1.setManaged(false);
        }

        if (suggestionQueue.size() >= 2) {
            SuggestionDatabase.Suggestion s2 = suggestionQueue.get(1);
            ((Label) suggestionPane2.getChildren().get(0)).setText(s2.getMessage());
            suggestionPane2.setVisible(true);
            suggestionPane2.setManaged(true);
            buttonBox2.setVisible(true);
            buttonBox2.setManaged(true);
            successLabel2.setVisible(false);
        } else {
            suggestionPane2.setVisible(false);
            suggestionPane2.setManaged(false);
        }
    }

    private void removeSuggestion(int index) {
        if (!suggestionQueue.isEmpty() && index < suggestionQueue.size()) {
            SuggestionDatabase.Suggestion s = suggestionQueue.remove(index);
            SuggestionDatabase.markAsViewed(s.getId());
        }
        refreshSuggestions();
    }

    @FXML private void handleDismiss1() { removeSuggestion(0); }
    @FXML private void handleDismiss2() { removeSuggestion(1); }

    @FXML
    private void handleSwitchOff1() {
        buttonBox1.setVisible(false);
        buttonBox1.setManaged(false);
        successLabel1.setVisible(true);
        PauseTransition delay = new PauseTransition(Duration.seconds(15));
        delay.setOnFinished(event -> removeSuggestion(0));
        delay.play();
    }

    @FXML
    private void handleSwitchOff2() {
        buttonBox2.setVisible(false);
        buttonBox2.setManaged(false);
        successLabel2.setVisible(true);
        PauseTransition delay = new PauseTransition(Duration.seconds(15));
        delay.setOnFinished(event -> removeSuggestion(1));
        delay.play();
    }

    // ----------------------------
    private void loadDailySummary() {
        User currentUser = Session.getCurrentUser();
        if (currentUser == null) return; // no user logged in

        String today = LocalDate.now().toString();
        List<DailySummaryDatabase.DailySummaryEntry> entries =
                DailySummaryDatabase.getDailySummaryByDate(currentUser.getId(), today);

        // Clear old data
        desc1.setText("N/A");
        desc2.setText("N/A");
        desc3.setText("N/A");
        descOther.setText("Others");
        energy1.setText("0.0");
        energy2.setText("0.0");
        energy3.setText("0.0");
        energy4.setText("0.0");

        double sumOthers = 0.0;
        double total = 0.0;

        for (int i = 0; i < entries.size(); i++) {
            DailySummaryDatabase.DailySummaryEntry e = entries.get(i);
            double energy = e.energy;
            total += energy;

            switch (i) {
                case 0 -> { desc1.setText(e.description); energy1.setText(String.format("%.1f", energy)); }
                case 1 -> { desc2.setText(e.description); energy2.setText(String.format("%.1f", energy)); }
                case 2 -> { desc3.setText(e.description); energy3.setText(String.format("%.1f", energy)); }
                default -> sumOthers += energy;
            }
        }

        energy4.setText(String.format("%.1f", sumOthers));
        energy5.setText(String.format("%.1f", total));
    }
}