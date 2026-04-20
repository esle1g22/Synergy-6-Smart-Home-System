package app.model;

import java.time.LocalDateTime;

/**
 * A class used to build a model of the power data receive from the ESP32.
 * This class handles:
 * - Power data details.
 */
public class PowerData {

    /** Date time of the data. **/
    private LocalDateTime startDateTime, endDateTime;
    /** Power consumed in Watt (W).**/
    private double value;


    /** Constructor for the power data class.
     * @param startDateTime Data starting timestamp.
     * @param endDateTime Data ending timestamp.
     * @param value Power consumed in unit of Watt (W). **/
    public PowerData(LocalDateTime startDateTime, LocalDateTime endDateTime, double value) {
        this.startDateTime = startDateTime;
        this.endDateTime = endDateTime;
        this.value = value;
    }

    /** Starting date time getter method.
     * @return Data starting timestamp.
     * **/
    public LocalDateTime getStartDateTime() {
        return startDateTime;
    }

    /** Ending date time getter method.
     * @return Data ending timestamp.
     * **/
    public LocalDateTime getEndDateTime() {
        return endDateTime;
    }

    /** Value getter method.
     * @return Power consumed in Watt (W).
     * **/
    public double getValue() {
        return value;
    }
}
