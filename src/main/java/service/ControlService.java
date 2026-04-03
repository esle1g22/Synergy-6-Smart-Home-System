package service;

import java.util.List;

public class ControlService {

    public void toggleAppliance(Appliance appliance) {
        if (appliance == null) {
            throw new IllegalArgumentException("Appliance cannot be null");
        }
        appliance.toggle();
    }

    public String getStatusText(Appliance appliance) {
        if (appliance == null) {
            throw new IllegalArgumentException("Appliance cannot be null");
        }
        return appliance.isOn() ? "ON" : "OFF";
    }

    public double calculateTotalUsage(List<Appliance> appliances) {
        if (appliances == null) {
            throw new IllegalArgumentException("Appliance list cannot be null");
        }

        double total = 0.0;
        for (Appliance appliance : appliances) {
            if (appliance != null && appliance.isOn()) {
                total += appliance.getPowerUsage();
            }
        }
        return total;
    }
}