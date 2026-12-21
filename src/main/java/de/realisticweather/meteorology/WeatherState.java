package de.realisticweather.meteorology;

/**
 * Diskrete Wetterlagen. severity ordnet die Staerke fuer die Hysterese:
 * hoeher bedeutet eine staerkere bzw. gefaehrlichere Wetterlage.
 */
public enum WeatherState {
    CLEAR(0),
    CLOUDY(1),
    OVERCAST(2),
    RAIN(3),
    SNOW(3),
    HEAVY_RAIN(4),
    THUNDERSTORM(5);

    private final int severity;

    WeatherState(int severity) {
        this.severity = severity;
    }

    public int severity() {
        return severity;
    }
}
