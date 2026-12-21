package de.realisticweather.meteorology;

import de.realisticweather.config.SimulationConfig;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TemperatureCalculatorTest {
    private final TemperatureCalculator calculator = new TemperatureCalculator();
    private final SimulationConfig config = SimulationConfig.defaults();

    @Test void dailyCycleAndAltitudeAffectTarget() {
        double midnight = calculator.calculate(20, 0.0, 0, 20, 100, config);
        double afternoon = calculator.calculate(20, 0.625, 0, 20, 100, config);
        double mountain = calculator.calculate(20, 0.625, 1_000, 20, 100, config);
        assertTrue(afternoon > midnight);
        assertEquals(6.5, afternoon - mountain, 0.01);
    }

    @Test void rejectsInvalidDayFraction() {
        assertThrows(IllegalArgumentException.class, () -> calculator.calculate(10, 1, 0, 10, 1, config));
    }
}
