package service;

public class SolarService {

    public double calculateSolarContribution(double solarGenerated, double totalUsage) {
        if (totalUsage <= 0) {
            return 0.0;
        }
        return (solarGenerated / totalUsage) * 100.0;
    }
}