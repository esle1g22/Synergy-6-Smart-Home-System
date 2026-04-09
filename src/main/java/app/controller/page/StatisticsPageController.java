package app.controller.page;

import app.core.Session;
import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.chart.*;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.util.Duration;
import app.database.SuggestionDatabase;
import app.database.DailySummaryDatabase;
import app.model.User;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import app.database.EnergyUseOverviewDatabase;
import app.database.BillImpactDatabase;
import javafx.scene.control.ChoiceBox;

public class StatisticsPageController {

    @FXML
    private ImageView backgroundImage7;
    @FXML
    private ImageView backgroundImage8;

    // ===== Suggestions =====
    @FXML private VBox suggestionPane1;
    @FXML private HBox buttonBox1;
    @FXML private Label successLabel1;

    @FXML private VBox suggestionPane2;
    @FXML private HBox buttonBox2;
    @FXML private Label successLabel2;
    @FXML private Label noSuggestionLabel;
    private List<SuggestionDatabase.Suggestion> suggestionQueue = new ArrayList<>();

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
    @FXML
    private Label noDataLabel; // <-- add this in FXML, initially invisible

    @FXML private LineChart<String, Number> energyChart;
    @FXML private CategoryAxis xAxis;
    @FXML private NumberAxis yAxis;

    @FXML private ChoiceBox<String> showByChoice;
    @FXML private ChoiceBox<Integer> dataCountChoice;

    // ----------------------------
    @FXML
    public void initialize() {
        // Stabilize chart behavior
        energyChart.setAnimated(false);
        xAxis.setTickLabelRotation(45);
        xAxis.setGapStartAndEnd(false);
        yAxis.setForceZeroInRange(false);
        // Prevent VBox from resizing the chart
        VBox.setVgrow(energyChart, Priority.NEVER);
        // Load image from resources folder
        try {
            Image img = new Image(getClass().getResourceAsStream("/images/weatherIcon.png"));
            backgroundImage7.setImage(img);
        } catch (Exception e) {
            e.printStackTrace();
        }

        successLabel1.setVisible(false);
        successLabel2.setVisible(false);

        loadDailySummary();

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

        updateDataCountOptions("Daily"); // set initial options

        showByChoice.getSelectionModel().selectedItemProperty().addListener((obs, oldV, newV) -> {
            if (newV == null) return; // 🔥 PREVENT NULL MODE
            updateDataCountOptions(newV); // update options dynamically
            User u = Session.getCurrentUser();
            if (u != null) loadEnergyBillChart(u.getId());
        });

        dataCountChoice.getSelectionModel().selectedItemProperty().addListener((obs, oldV, newV) -> {
            if (newV == null) return; // 🔥 PREVENT CRASH
            User u = Session.getCurrentUser();
            if (u != null) loadEnergyBillChart(u.getId());
        });
    }

    private int getSafeCount(String mode) {
        Integer value = dataCountChoice.getValue();

        if (value == null) {
            // STRICT: always use first available option (no "default logic")
            if (!dataCountChoice.getItems().isEmpty()) {
                value = dataCountChoice.getItems().get(0);
                dataCountChoice.setValue(value); // fix UI too
            } else {
                return 0; // fallback (should never happen)
            }
        }

        return switch (mode) {
            case "Hourly" -> Math.min(value, 24);
            case "Daily" -> Math.min(value, 15);
            case "Weekly" -> Math.min(value, 5);
            case "Monthly" -> Math.min(value, 12);
            default -> value;
        };
    }

    private void updateDataCountOptions(String mode) {
        dataCountChoice.getItems().clear();

        switch (mode) {
            case "Hourly" -> dataCountChoice.getItems().addAll(6, 12, 18, 24);
            case "Daily"  -> dataCountChoice.getItems().addAll(5, 10, 15);
            case "Weekly" -> dataCountChoice.getItems().addAll(4, 5);
            case "Monthly"-> dataCountChoice.getItems().addAll(6, 12);
            default -> dataCountChoice.getItems().add(10); // fallback
        }

        // set default value to the first item
        if (!dataCountChoice.getItems().isEmpty()) {
            dataCountChoice.setValue(dataCountChoice.getItems().get(0));
        }
    }

    private void loadEnergyBillChart(int userId) {
        List<EnergyData> dataList = fetchEnergyData(userId);

        XYChart.Series<String, Number> energySeries = new XYChart.Series<>();
        energySeries.setName("Energy Use (kWh)");

        XYChart.Series<String, Number> billSeries = new XYChart.Series<>();
        billSeries.setName("Bill Impact (RM)");

        int maxCount = Math.min(getMaxPointsForMode(showByChoice.getValue()), dataList.size());
        // 🔥 IMPORTANT: reset categories
        xAxis.setAutoRanging(false);
        xAxis.getCategories().clear();

        for (int i = 0; i < maxCount; i++) {
            EnergyData data = dataList.get(i);
            String mode = showByChoice.getValue();
            String label;

            switch (mode) {
                case "Hourly" ->
                        label = String.format("%02d:00", data.getHour());

                case "Daily", "Weekly" ->
                        label = data.getStartDate()
                                .format(DateTimeFormatter.ofPattern("dd MMM"));

                case "Monthly" ->
                        label = data.getStartDate()
                                .format(DateTimeFormatter.ofPattern("MMM yy"));

                default ->
                        label = "";
            }

            // ✅ MAKE DUPLICATE LABEL UNIQUE (INVISIBLE)
            String originalLabel = label;
            while (xAxis.getCategories().contains(label)) {
                label += " "; // add invisible space
            }

            // ✅ THIS LINE IS MISSING
            xAxis.getCategories().add(label);

            double offset = 0.2; // small value
            energySeries.getData().add(new XYChart.Data<>(label, data.getEnergyUse()));
            billSeries.getData().add(new XYChart.Data<>(label, data.getBillImpact()));
        }

        Platform.runLater(() -> {
            // Clear old data
            energyChart.getData().clear();
            energyChart.layout(); // 🔥 force UI refresh

            // Add new series
            energyChart.getData().addAll(energySeries, billSeries);

            // Rotate labels
            xAxis.setTickLabelRotation(45);

            // Auto-scale Y-axis
            yAxis.setAutoRanging(true);

            // Show symbols
            boolean tooManyPoints = maxCount > 12;
            if (tooManyPoints) {
                // Optionally, you can show a tooltip or allow mouse drag zoom
                energyChart.setOnScroll(event -> {
                    double deltaY = event.getDeltaY();
                    if (deltaY != 0) {
                        yAxis.setUpperBound(yAxis.getUpperBound() * (deltaY > 0 ? 0.9 : 1.1));
                        yAxis.setLowerBound(yAxis.getLowerBound() * (deltaY > 0 ? 0.9 : 1.1));
                    }
                });
            }
            energyChart.setCreateSymbols(!tooManyPoints);
            energyChart.setAnimated(false);


            // Color lines
            for (int i = 0; i < energyChart.getData().size(); i++) {
                XYChart.Series<String, Number> series = energyChart.getData().get(i);

                String color = (i == 0) ? "black" : "#D3D3D3";

                // ✅ Line color (same as before)
                Node line = series.getNode().lookup(".chart-series-line");
                if (line != null) {
                    line.setStyle("-fx-stroke: " + color + "; -fx-stroke-width: 2px;");
                }

                // ✅ ADD THIS → Bullet color
                for (XYChart.Data<String, Number> data : series.getData()) {
                    if (data.getNode() != null) {
                        data.getNode().setStyle(
                                "-fx-background-color: " + color + ", white;"
                        );
                    }
                }
            }
        });
    }

    private int getMaxPointsForMode(String mode) {
        return getSafeCount(mode);
    }

    private int getDefaultDataCount(String mode) {
        return switch (mode) {
            case "Hourly" -> 24;
            case "Daily" -> 15;
            case "Weekly" -> 5;
            case "Monthly" -> 12;
            default -> 10;
        };
    }

    private List<EnergyData> fetchEnergyData(int userId) {
        String mode = showByChoice.getValue();

        return switch (mode) {
            case "Hourly" -> fetchHourlyData(userId);
            case "Daily" -> fetchDailyData(userId);
            case "Weekly" -> fetchWeeklyData(userId);
            case "Monthly" -> fetchMonthlyData(userId);
            default -> new ArrayList<>();
        };
    }


    private List<EnergyData> fetchHourlyData(int userId) {
        List<EnergyData> list = new ArrayList<>();
        LocalDate today = LocalDate.now();
        int currentHour = LocalTime.now().getHour();

        int count = getSafeCount("Hourly");

        for (int i = 0; i < count; i++) {
            int hour = currentHour - (count - 1 - i);

            if (hour < 0) continue; // avoid negative

            double energyUse = EnergyUseOverviewDatabase.getEnergyUseByHour(userId, today, hour);
            double billImpact = BillImpactDatabase.getBillByHour(userId, today, hour);

            list.add(new EnergyData(today, today, energyUse, billImpact, hour));
        }

        return list;
    }

    private List<EnergyData> fetchDailyData(int userId) {
        List<EnergyData> list = new ArrayList<>();

        int count = getSafeCount("Daily");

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

        int weeks = getSafeCount("Weekly");

        for (int i = 0; i < weeks; i++) {
            LocalDate end = LocalDate.now().minusWeeks(i);
            LocalDate start = end.minusDays(6);

            double energyUse = EnergyUseOverviewDatabase.getEnergyUseBetween(userId, start, end);
            double billImpact = BillImpactDatabase.getBillBetween(userId, start, end);

            list.add(0, new EnergyData(start, end, energyUse, billImpact)); // ✅ oldest first
        }

        return list;
    }

    private List<EnergyData> fetchMonthlyData(int userId) {
        List<EnergyData> list = new ArrayList<>();

        int count = getSafeCount("Monthly");
        LocalDate now = LocalDate.now();

        for (int i = 0; i < count; i++) {
            LocalDate start = now.minusMonths(count - 1 - i).withDayOfMonth(1);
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
        // 🔥 Get current user ID
        int currentUserId = Session.getCurrentUser() != null ? Session.getCurrentUser().getId() : -1;

        if (currentUserId == -1) {
            // No logged-in user → show "No suggestions"
            suggestionPane1.setVisible(false);
            suggestionPane1.setManaged(false);
            suggestionPane2.setVisible(false);
            suggestionPane2.setManaged(false);

            buttonBox1.setVisible(false);
            buttonBox1.setManaged(false);
            buttonBox2.setVisible(false);
            buttonBox2.setManaged(false);

            successLabel1.setVisible(false);
            successLabel2.setVisible(false);

            noSuggestionLabel.setText("No suggestions available");
            noSuggestionLabel.setVisible(true);
            noSuggestionLabel.setManaged(true);

            return;
        }

        // 🔥 Fetch today’s suggestions for this user
        suggestionQueue = SuggestionDatabase.getSuggestionsForToday(currentUserId);

        // ✅ CASE 1: NO SUGGESTIONS
        if (suggestionQueue == null || suggestionQueue.isEmpty()) {
            suggestionPane1.setVisible(false);
            suggestionPane1.setManaged(false);

            suggestionPane2.setVisible(false);
            suggestionPane2.setManaged(false);

            buttonBox1.setVisible(false);
            buttonBox1.setManaged(false);

            buttonBox2.setVisible(false);
            buttonBox2.setManaged(false);

            successLabel1.setVisible(false);
            successLabel2.setVisible(false);

            noSuggestionLabel.setText("No suggestions available");
            noSuggestionLabel.setVisible(true);
            noSuggestionLabel.setManaged(true);
            noSuggestionLabel.setMaxWidth(Double.MAX_VALUE); // allow it to expand
            VBox.setVgrow(noSuggestionLabel, Priority.ALWAYS); // optional if you want it to grow vertically
            noSuggestionLabel.setAlignment(Pos.CENTER); // optional, center text horizontally

            // 🔥 Set background color to match suggestion cards
            noSuggestionLabel.setStyle(
                    "-fx-background-color: #f7e897; " +
                            "-fx-padding: 10; " +           // optional: add padding
                            "-fx-background-radius: 5;"    // optional: rounded corners
            );

            return;
        }

        // ❌ HIDE "No suggestion" label if we have data
        noSuggestionLabel.setVisible(false);
        noSuggestionLabel.setManaged(false);

        // ✅ FIRST suggestion
        if (suggestionQueue.size() >= 1) {
            SuggestionDatabase.Suggestion s1 = suggestionQueue.get(0);
            ((Label) suggestionPane1.getChildren().get(0)).setText(s1.getMessage());

            suggestionPane1.setVisible(true);
            suggestionPane1.setManaged(true);
            buttonBox1.setVisible(true);
            buttonBox1.setManaged(true);
            successLabel1.setVisible(false);
        }

        // ✅ SECOND suggestion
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

    private void removeSuggestion(SuggestionDatabase.Suggestion s) {
        if (s != null) {
            SuggestionDatabase.markAsViewed(s.getId());
            suggestionQueue.remove(s);
            refreshSuggestions();
        }
    }

    @FXML
    private void handleDismiss1() {
        if (!suggestionQueue.isEmpty()) {
            removeSuggestion(suggestionQueue.get(0));
        }
    }

    @FXML
    private void handleDismiss2() {
        if (suggestionQueue.size() >= 2) {
            removeSuggestion(suggestionQueue.get(1));
        } else if (suggestionQueue.size() == 1) {
            removeSuggestion(suggestionQueue.get(0));
        }
    }

    @FXML
    private void handleSwitchOff1() {
        if (!suggestionQueue.isEmpty()) {
            SuggestionDatabase.Suggestion s = suggestionQueue.get(0);
            SuggestionDatabase.markAsViewed(s.getId());

            // Show success label immediately
            successLabel1.setVisible(true);
            buttonBox1.setVisible(false);
            buttonBox1.setManaged(false);

            // Remove the suggestion after 5 seconds
            PauseTransition delay = new PauseTransition(Duration.seconds(5));
            delay.setOnFinished(e -> removeSuggestion(s));
            delay.play();
        }
    }

    @FXML
    private void handleSwitchOff2() {
        if (suggestionQueue.size() >= 2) {
            SuggestionDatabase.Suggestion s = suggestionQueue.get(1);
            SuggestionDatabase.markAsViewed(s.getId());

            successLabel2.setVisible(true);
            buttonBox2.setVisible(false);
            buttonBox2.setManaged(false);

            PauseTransition delay = new PauseTransition(Duration.seconds(5));
            delay.setOnFinished(e -> removeSuggestion(s));
            delay.play();
        } else if (suggestionQueue.size() == 1) {
            handleSwitchOff1(); // fallback if only one suggestion left
        }
    }

    // ----------------------------
    private void loadDailySummary() {
        User currentUser = Session.getCurrentUser();
        if (currentUser == null) return; // no user logged in

        String today = LocalDate.now().toString();
        List<DailySummaryDatabase.DailySummaryEntry> entries =
                DailySummaryDatabase.getDailySummaryByDate(currentUser.getId(), today);

        if (entries.isEmpty()) {
            // Hide the grid and show the no-data label
            summaryGrid.setVisible(false);
            summaryGrid.setManaged(false);

            try {
                Image img = new Image(getClass().getResourceAsStream("/images/nodata.png"));
                backgroundImage8.setImage(img);
                backgroundImage8.setVisible(true);
                backgroundImage8.setManaged(true);
            } catch (Exception e) {
                e.printStackTrace();
            }
            return;
        }

        // If we have data, show the grid and hide the no-data label
        summaryGrid.setVisible(true);
        summaryGrid.setManaged(true);

        backgroundImage8.setVisible(false);
        backgroundImage8.setManaged(false);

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