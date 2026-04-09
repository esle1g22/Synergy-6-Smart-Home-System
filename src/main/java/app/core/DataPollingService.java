package app.core;

import app.database.ApplianceDatabase;
import app.model.Appliance;
import app.model.PowerData;
import javafx.application.Platform;

import java.lang.reflect.Array;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class DataPollingService {

    private static ScheduledExecutorService executor;
    private static final APIHandler apiHandler = new APIHandler();
    private static final List<OnDataReceivedListener> listeners = new ArrayList<>();
    private static int currentUserId = -1;
    private static final int intervalSeconds = 120;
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
        executor.scheduleAtFixedRate(() -> {
            try {
                List<Appliance> applianceArrayList = ApplianceDatabase.getAllAppliancesByUser(currentUserId);
                for (Appliance appliance : applianceArrayList) {
                    List<PowerData> data;
                    if (appliance.getIpAddress() != null) {
                        data = apiHandler.getData(appliance.getId());
                    } else {
                        data = apiHandler.getDummyData(2);
                    }
                    if (data != null && !data.isEmpty()) {
                        System.out.println(appliance.getId() + " consumed " + data.getFirst().getValue() + " from " + data.getFirst().getStartDateTime() + " to " + data.getFirst().getEndDateTime());
                    }
                    //** UPDATE DATA BASED ON APP ID **//
                }

                // Notify all registered listeners on JavaFX thread
                Platform.runLater(() -> {
                    for (OnDataReceivedListener listener : listeners) {
                        listener.onDataReceived();
                    }
                });

            } catch (Exception e) {
                System.err.println("Polling error: " + e.getMessage());
                // Silently continue, next tick will retry
            }
        }, 0, intervalSeconds, TimeUnit.SECONDS);

        System.out.println("DataPollingService started.");
    }

    /**
     * Stop the background polling service.
     * Call this on logout or app close.
     */
    public static void shutdown() {
        if (executor != null && !executor.isShutdown()) {
            executor.shutdown();
            System.out.println("DataPollingService stopped.");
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

    /**
     * Check if the polling service is currently running.
     */
    public static boolean isRunning() {
        return executor != null && !executor.isShutdown();
    }

    public static int getIntervalMinutes() {
        return intervalMinutes;
    }

}