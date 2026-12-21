package de.realisticweather.meteorology;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class WeatherStateClassifierTest {

    @Test
    void worseningIsAppliedImmediately() {
        assertEquals(WeatherState.HEAVY_RAIN,
                WeatherStateClassifier.applyHysteresis(
                        WeatherState.RAIN, WeatherState.HEAVY_RAIN, 0, 20));
    }

    @Test
    void improvementWaitsUntilMinimumHoldTime() {
        assertEquals(WeatherState.THUNDERSTORM,
                WeatherStateClassifier.applyHysteresis(
                        WeatherState.THUNDERSTORM, WeatherState.RAIN, 19, 20));
        assertEquals(WeatherState.RAIN,
                WeatherStateClassifier.applyHysteresis(
                        WeatherState.THUNDERSTORM, WeatherState.RAIN, 20, 20));
    }

    @Test
    void equalSeverityTransitionIsNotDelayed() {
        assertEquals(WeatherState.SNOW,
                WeatherStateClassifier.applyHysteresis(
                        WeatherState.RAIN, WeatherState.SNOW, 0, 20));
    }

    @Test
    void rejectsNegativeTickCounts() {
        assertThrows(IllegalArgumentException.class,
                () -> WeatherStateClassifier.applyHysteresis(
                        WeatherState.RAIN, WeatherState.CLEAR, -1, 20));
    }
}
