package de.realisticweather.meteorology;

import de.realisticweather.config.SimulationConfig;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class WindCalculatorTest {
    private final WindCalculator calculator = new WindCalculator();
    @Test void windRespondsToPressureGradientAndSmoothsDirection() {
        var wind = calculator.calculate(2, 350, 8, 10, 1, SimulationConfig.defaults());
        assertTrue(wind.speedMetersPerSecond() > 2);
        assertTrue(wind.directionDegrees() >= 0 && wind.directionDegrees() < 360);
        assertTrue(wind.gustMetersPerSecond() >= wind.speedMetersPerSecond());
    }
}
