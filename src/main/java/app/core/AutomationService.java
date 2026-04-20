package app.core;

import app.database.ApplianceDatabase;
import app.database.CompressionService;
import app.database.EnergyConsumptionDatabase;
import app.database.SuggestionDatabase;
import app.model.Appliance;
import app.model.PowerData;
import app.util.SuggestionLoader;
import javafx.application.Platform;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class AutomationService {

    private static ScheduledExecutorService executor;
    private static final ApiHandler apiHandler = new ApiHandler();
    private static final List<OnDataReceivedListener> listeners = new ArrayList<>();
    private static int currentUserId = -1;
    private static final int intervalSeconds = 600;
    private static final int intervalMinutes = intervalSeconds / 60;

    /**
     * Start the background polling service.
     *
     * @param userId Current users Id appliances.
     */
    public static void start(int userId) {
        // Prevent duplicate executors if called twice
        if (executor != null && !executor.isShutdown()) {
            return;
        }

        // User Id setup for running all appliances
        currentUserId = userId;

        // New thread setup and stop when the app closed
        executor = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "DataPollingThread");
            t.setDaemon(true);
            return t;
        });

        // Schedule with timer
        executor.scheduleAtFixedRate(AutomationService::automationTask, 0, intervalSeconds, TimeUnit.SECONDS);
        System.out.println("AutomationService started.");
    }

    /**
     * Stop the background polling service.
     * Call this on logout or app close.
     */
    public static void shutdown() {
        if (executor != null && !executor.isShutdown()) {
            executor.shutdown();
            System.out.println("AutomationService stopped.");
        }
    }

    /**
     * Register a listener to receive polled data.
     * @param listener The controller or class that wants live data.
     */
    public static void addListener(OnDataReceivedListener listener) {
        if (!listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    /**
     * Unregister a listener when a page is no longer active.
     * @param listener The controller to remove.
     */
    public static void removeListener(OnDataReceivedListener listener) {
        listeners.remove(listener);
    }

    // Extract shared logic
    private static void automationTask() {
        dataPolling();
        randomSuggestionInsert();
        updateAllListener();
        CompressionService.runAll();
    }

    private static void dataPolling() {
        List<Appliance> applianceArrayList = ApplianceDatabase.getAllAppliancesByUser(currentUserId);
        for (Appliance appliance : applianceArrayList) {
            List<PowerData> data;
            if (appliance.getIpAddress() != null) {
                data = apiHandler.getData(appliance.getId());
            } else {
                data = apiHandler.getDummyData(1);
            }
            EnergyConsumptionDatabase.importPowerData(appliance.getId(), data);
        }
    }

    // Random suggestion adding
    public static void randomSuggestionInsert() {
        String randomSuggestion = SuggestionLoader.randomSuggestion();
        if (randomSuggestion != null) SuggestionDatabase.addSuggestion(currentUserId, randomSuggestion);
    }


    // Then both the scheduler and pollNow() call the same method
    public static void updateAllListener() {
        if (executor == null || executor.isShutdown()) return;
        Platform.runLater(() -> {
            for (OnDataReceivedListener listener : listeners) {
                listener.onDataReceived();
            }
        });
    }

    public static int getIntervalMinutes() {
        return intervalMinutes;
    }


}