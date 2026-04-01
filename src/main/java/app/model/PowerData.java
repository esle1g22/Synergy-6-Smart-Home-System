package app.model;

import java.time.LocalDateTime;

/**
 * A class used to build a model of the power data receive from the ESP32.
 * This class handles:
 * - Power data details.
 */
public class PowerData {

    /** The type of the data, might be: hourly or daily. **/
    private String type;
    /** Date time of the data. **/
    private LocalDateTime datetime;
    /** Power consumed in Watt (W).**/
    private double value;


    /** Constructor for the power data class.
     * @param type Data's type such as hourly or daily.
     * @param datetime Data's timestamp.
     * @param value Power consumed in unit of Watt (W). **/
    public PowerData(String type, LocalDateTime datetime, double value) {
        this.type = type;
        this.datetime = datetime;
        this.value = value;
    }

    /** Type getter method.
     * @return Data type which is hourly or daily.
     * **/
    public String getType() {
        return type;
    }

    /** DateTime getter method.
     * @return Data timestamp.
     * **/
    public LocalDateTime getDateTime() {
        return datetime;
    }

    /** Value getter method.
     * @return Power consumed in Watt (W).
     * **/
    public double getValue() {
        return value;
    }
}
