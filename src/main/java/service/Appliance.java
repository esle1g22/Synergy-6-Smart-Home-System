package service;

public class Appliance {
    private String name;
    private boolean on;
    private double powerUsage;

    public Appliance(String name, boolean on, double powerUsage) {
        this.name = name;
        this.on = on;
        this.powerUsage = powerUsage;
    }

    public String getName() {
        return name;
    }

    public boolean isOn() {
        return on;
    }

    public double getPowerUsage() {
        return powerUsage;
    }

    public void toggle() {
        on = !on;
    }
}