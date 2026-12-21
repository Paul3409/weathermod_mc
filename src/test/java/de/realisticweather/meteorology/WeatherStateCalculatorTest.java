package de.realisticweather.meteorology;

import de.realisticweather.config.SimulationConfig;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class WeatherStateCalculatorTest {
    private final WeatherStateCalculator calculator = new WeatherStateCalculator();
    private final SimulationConfig config = SimulationConfig.defaults();
    @Test void derivesRainSnowCloudAndClearStates() {
        assertEquals(WeatherState.CLEAR, calculator.determine(20, 40, 1_010, 0, config));
        assertEquals(WeatherState.CLOUDY, calculator.determine(20, 75, 1_010, 0, config));
        assertEquals(WeatherState.RAIN, calculator.determine(12, 90, 1_000, 0.4, config));
        assertEquals(WeatherState.SNOW, calculator.determine(-2, 90, 1_000, 0.4, config));
    }
    @Test void rejectsInvalidHumidity() {
        assertThrows(IllegalArgumentException.class, () -> calculator.determine(10, 101, 1_000, 0, config));
    }
}
