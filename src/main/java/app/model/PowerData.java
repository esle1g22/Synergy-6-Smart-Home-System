package app.model;

public class PowerData {
    private String type;
    private String date;
    private double value;

    public PowerData(String type, String date, double value) {
        this.type = type;
        this.date = date;
        this.value = value;
    }

    public String getType() {
        return type;
    }

    public String getDate() {
        return date;
    }

    public double getValue() {
        return value;
    }
}