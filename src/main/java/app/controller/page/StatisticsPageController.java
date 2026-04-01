package app.controller.page;

import app.core.Session;
import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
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

    @FXML
    private ImageView backgroundImage7;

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
        // Load image from resources folder
        try {
            Image img = new Image(getClass().getResourceAsStream("/images/weatherIcon.png"));
            backgroundImage7.setImage(img);
        } catch (Exception e) {
            e.printStackTrace();
        }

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
        showByChoice.getItems().addAll("Hourly", "Daily", "Weekly", "Monthly");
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
        energySeries.setName("Energy Use (kWh)");

        XYChart.Series<String, Number> billSeries = new XYChart.Series<>();
        billSeries.setName("Bill Impact (RM)");

        int maxCount = Math.min(dataCountChoice.getValue(), dataList.size());
        double maxEnergy = 0;
        double maxBill = 0;

        for (int i = 0; i < maxCount; i++) {
            EnergyData data = dataList.get(i);
            String mode = showByChoice.getValue();
            String label;

            if ("Hourly".equals(mode)) {
                label = data.getHour() + ":00"; // e.g., "0:00", "1:00" …
            } else if ("Daily".equals(mode)) {
                label = data.getStartDate().format(DateTimeFormatter.ofPattern("dd MMM"));
            } else if ("Weekly".equals(mode)) {
                label = data.getStartDate().format(DateTimeFormatter.ofPattern("dd MMM"));
            } else {
                label = data.getStartDate().format(DateTimeFormatter.ofPattern("MMM"));
            }

            energySeries.getData().add(new XYChart.Data<>(label, data.getEnergyUse()));
            billSeries.getData().add(new XYChart.Data<>(label, data.getBillImpact()));

            if (data.getEnergyUse() > maxEnergy) maxEnergy = data.getEnergyUse();
            if (data.getBillImpact() > maxBill) maxBill = data.getBillImpact();
        }

        energyChart.getData().clear();
        energyChart.getData().addAll(energySeries, billSeries);

        Platform.runLater(() -> {
            for (XYChart.Series<String, Number> series : energyChart.getData()) {
                for (XYChart.Data<String, Number> data : series.getData()) {
                    if (series.getName().equals("Energy Use (kWh)")) {
                        data.getNode().setStyle("-fx-bar-fill: black;");
                    } else if (series.getName().equals("Bill Impact (RM)")) {
                        data.getNode().setStyle("-fx-bar-fill: #D3D3D3;"); // light grey
                    }
                }
            }
        });

        xAxis.setTickLabelRotation(45);
        energyChart.setCategoryGap(20);
        energyChart.setBarGap(5);

        double max = Math.max(maxEnergy, maxBill);
        if (max == 0) yAxis.setAutoRanging(true);
        else {
            double niceUpper = Math.ceil(max / 10.0) * 10;
            yAxis.setAutoRanging(false);
            yAxis.setLowerBound(0);
            yAxis.setUpperBound(niceUpper);
            yAxis.setTickUnit(niceUpper / 5);
        }
    }

    private List<EnergyData> fetchEnergyData(int userId) {
        String mode = showByChoice.getValue();

        return switch (mode) {
            case "Hourly" -> fetchHourlyData(userId);
            case "Daily" -> fetchDailyData(userId);
            case "Weekly" -> fetchWeeklyData(userId);
            default -> fetchMonthlyData(userId);
        };
    }


    private List<EnergyData> fetchHourlyData(int userId) {
        List<EnergyData> list = new ArrayList<>();
        LocalDate today = LocalDate.now();

        // Assuming your database can give hourly data
        for (int hour = 0; hour < 24; hour++) {
            double energyUse = EnergyUseOverviewDatabase.getEnergyUseByHour(userId, today, hour);
            double billImpact = BillImpactDatabase.getBillByHour(userId, today, hour);

            // For hourly, startDate will carry the hour info
            list.add(new EnergyData(today, today, energyUse, billImpact, hour));
        }

        return list;
    }

    private List<EnergyData> fetchDailyData(int userId) {
        List<EnergyData> list = new ArrayList<>();
        int count = dataCountChoice.getValue();

        for (int i = 0; i < count; i++) {
            LocalDate date = LocalDate.now().minusDays(count - 1 - i);

            double energyUse = EnergyUseOverviewDatabase.getEnergyUseByDate(userId, date);
            double billImpact = BillImpactDatabase.getBillByDate(userId, date);

            list.add(new EnergyData(date, date, energyUse, billImpact));
        }
        return list;
    }

    private List<EnergyData> fetchWeeklyData(int userId) {
        List<EnergyData> list = new ArrayList<>();
        int weeks = Math.min(dataCountChoice.getValue(), 4);

        for (int i = 0; i < weeks; i++) {
            LocalDate end = LocalDate.now().minusWeeks(i);
            LocalDate start = end.minusDays(6);

            double energyUse = EnergyUseOverviewDatabase.getEnergyUseBetween(userId, start, end);
            double billImpact = BillImpactDatabase.getBillBetween(userId, start, end);

            list.add(0, new EnergyData(start, end, energyUse, billImpact));
        }
        return list;
    }

    private List<EnergyData> fetchMonthlyData(int userId) {
        List<EnergyData> list = new ArrayList<>();
        int count = Math.min(dataCountChoice.getValue(), 12); // max 12 months

        int currentYear = LocalDate.now().getYear(); // get current year

        // Loop from January to December
        for (int m = 1; m <= count; m++) {
            LocalDate start = LocalDate.of(currentYear, m, 1);
            LocalDate end = start.withDayOfMonth(start.lengthOfMonth());

            double energyUse = EnergyUseOverviewDatabase.getEnergyUseBetween(userId, start, end);
            double billImpact = BillImpactDatabase.getBillBetween(userId, start, end);

            list.add(new EnergyData(start, end, energyUse, billImpact));
        }

        return list;
    }

    public static class EnergyData {
        private LocalDate startDate;
        private LocalDate endDate;
        private double energyUse;
        private double billImpact;
        private int hour; // 0–23 for hourly, -1 otherwise

        public EnergyData(LocalDate startDate, LocalDate endDate, double energyUse, double billImpact, int hour) {
            this.startDate = startDate;
            this.endDate = endDate;
            this.energyUse = energyUse;
            this.billImpact = billImpact;
            this.hour = hour;
        }

        // convenience constructor for daily/weekly/monthly
        public EnergyData(LocalDate startDate, LocalDate endDate, double energyUse, double billImpact) {
            this(startDate, endDate, energyUse, billImpact, -1);
        }

        public LocalDate getStartDate() { return startDate; }
        public LocalDate getEndDate() { return endDate; }
        public double getEnergyUse() { return energyUse; }
        public double getBillImpact() { return billImpact; }
        public int getHour() { return hour; }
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