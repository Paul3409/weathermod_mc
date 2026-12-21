package de.realisticweather.meteorology;

import de.realisticweather.config.SimulationConfig;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PressureCalculatorTest {
    private final PressureCalculator calculator = new PressureCalculator();
    @Test void pressureMovesTowardTargetAndClassifiesSystems() {
        var config = SimulationConfig.defaults();
        assertTrue(calculator.calculate(1_000, 1_020, 1, config) > 1_000);
        assertEquals(PressureSystemType.HIGH, calculator.classify(1_010, 1_000, config));
        assertEquals(PressureSystemType.LOW, calculator.classify(990, 1_000, config));
        assertEquals(PressureSystemType.NEUTRAL, calculator.classify(1_002, 1_000, config));
    }
}
