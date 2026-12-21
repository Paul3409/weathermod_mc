package de.realisticweather.meteorology;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class AtmosphericConditionsTest {
    @Test void snapshotIsValidated() {
        var snapshot = new AtmosphericConditions(18, 60, 1_013, 4, 270, 6,
                WeatherState.CLOUDY, PressureSystemType.NEUTRAL);
        assertEquals(18, snapshot.temperatureCelsius());
        assertThrows(IllegalArgumentException.class, () -> new AtmosphericConditions(
                18, 60, 1_013, 8, 270, 6, WeatherState.CLOUDY, PressureSystemType.NEUTRAL));
    }
}
