package app.core;

import app.model.PowerData;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class DataPollingService {

    private static ScheduledExecutorService executor;
    private static final APIHandler apiHandler = new APIHandler();
    private static final List<OnDataReceivedListener> listeners = new ArrayList<>();

    /**
     * Start the background polling service.
     * @param applianceID Unique appliances ID.
     * @param intervalSeconds How often to poll in seconds.
     */
    public static void start(int applianceID, int intervalSeconds) {
        // Prevent duplicate executors if called twice
        if (executor != null && !executor.isShutdown()) {
            return;
        }

        executor = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "DataPollingThread");
            t.setDaemon(true); // Automatically dies when JavaFX app closes
            return t;
        });

        executor.scheduleAtFixedRate(() -> {
            try {
                List<PowerData> data = null;
                if (true) {
                    data = apiHandler.getData(applianceID);
                } else {
                    data = apiHandler.getDummyData(2);
                }
                if (data != null && !data.isEmpty()) {
                    System.out.println(applianceID + " consumed " + data.getFirst().getValue() + " from " + data.getFirst().getStartDateTime() + " to " + data.getFirst().getEndDateTime());
                }
                // Notify all registered listeners on JavaFX thread
                javafx.application.Platform.runLater(() -> {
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
}