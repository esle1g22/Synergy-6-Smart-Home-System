package service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.Arrays;
import java.util.Collections;
import static org.junit.jupiter.api.Assertions.*;

public class ControlServiceTest {

    private ControlService controlService;
    private Appliance fan;
    private Appliance lamp;
    private Appliance tv;

    @BeforeEach
    void setUp() {
        controlService = new ControlService();
        fan = new Appliance("Fan", false, 75.0);
        lamp = new Appliance("Lamp", false, 20.0);
        tv = new Appliance("TV", true, 100.0);
    }

    @Test
    void toggleApplianceOnTest() {
        controlService.toggleAppliance(fan);
        assertTrue(fan.isOn());
    }

    @Test
    void toggleApplianceOffTest() {
        controlService.toggleAppliance(tv);
        assertFalse(tv.isOn());
    }

    @Test
    void getStatusTextOnTest() {
        assertEquals("ON", controlService.getStatusText(tv));
    }

    @Test
    void getStatusTextOffTest() {
        assertEquals("OFF", controlService.getStatusText(fan));
    }

    @Test
    void calculateTotalUsageTest() {
        double total = controlService.calculateTotalUsage(Arrays.asList(fan, lamp, tv));
        assertEquals(100.0, total);
    }

    @Test
    void calculateTotalUsageEmptyListTest() {
        double total = controlService.calculateTotalUsage(Collections.emptyList());
        assertEquals(0.0, total);
    }

    @Test
    void toggleApplianceNullTest() {
        assertThrows(IllegalArgumentException.class, () -> controlService.toggleAppliance(null));
    }
}