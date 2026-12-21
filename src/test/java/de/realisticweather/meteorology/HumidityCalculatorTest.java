package de.realisticweather.meteorology;

import de.realisticweather.config.SimulationConfig;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class HumidityCalculatorTest {
    private final HumidityCalculator calculator = new HumidityCalculator();
    @Test void warmingReducesRelativeHumidity() {
        double result = calculator.calculate(70, 10, 20, 0, 1, SimulationConfig.defaults());
        assertTrue(result < 70);
    }
    @Test void humidityIsClamped() {
        double result = calculator.calculate(99, 5, 0, 100, 24, SimulationConfig.defaults());
        assertEquals(100, result);
    }
}
