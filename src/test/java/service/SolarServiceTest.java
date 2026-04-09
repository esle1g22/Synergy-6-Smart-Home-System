package service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class SolarServiceTest {

    private SolarService solarService;

    @BeforeEach
    void setUp() {
        solarService = new SolarService();
    }

    @Test
    void calculateSolarContributionTest() {
        assertEquals(40.0, solarService.calculateSolarContribution(40.0, 100.0));
    }

    @Test
    void calculateSolarContributionZeroUsageTest() {
        assertEquals(0.0, solarService.calculateSolarContribution(40.0, 0.0));
    }

    @Test
    void calculateSolarContributionFullCoverageTest() {
        assertEquals(100.0, solarService.calculateSolarContribution(100.0, 100.0));
    }

    @Test
    void calculateSolarContributionLowGenerationTest() {
        assertEquals(15.0, solarService.calculateSolarContribution(15.0, 100.0));
    }

    @Test
    void calculateSolarContributionNegativeInputTest() {
        assertTrue(solarService.calculateSolarContribution(-10.0, 100.0) <= 0.0);
    }
}
