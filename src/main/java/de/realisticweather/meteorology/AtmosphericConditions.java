package de.realisticweather.meteorology;

/**
 * Unveraenderlicher Snapshot eines Atmosphaerenzustands.
 * SI-Einheiten: Grad Celsius, Prozent, hPa, m/s und Grad (0 = Nord, 90 = Ost).
 */
public record AtmosphericConditions(
        double temperatureCelsius,
        double relativeHumidityPercent,
        double pressureHpa,
        double windSpeedMetersPerSecond,
        double windDirectionDegrees,
        double windGustMetersPerSecond,
        WeatherState weatherState,
        PressureSystemType pressureSystemType) {

    public AtmosphericConditions {
        requireFinite("temperatureCelsius", temperatureCelsius);
        requireRange("relativeHumidityPercent", relativeHumidityPercent, 0.0, 100.0);
        requireRange("pressureHpa", pressureHpa, 800.0, 1_200.0);
        requireRange("windSpeedMetersPerSecond", windSpeedMetersPerSecond, 0.0, 150.0);
        requireRange("windDirectionDegrees", windDirectionDegrees, 0.0, 360.0);
        requireRange("windGustMetersPerSecond", windGustMetersPerSecond, 0.0, 200.0);
        if (windDirectionDegrees == 360.0) {
            throw new IllegalArgumentException("windDirectionDegrees muss in [0, 360) liegen.");
        }
        if (weatherState == null || pressureSystemType == null) {
            throw new IllegalArgumentException("Wetter- und Drucksystemzustand duerfen nicht null sein.");
        }
        if (windGustMetersPerSecond < windSpeedMetersPerSecond) {
            throw new IllegalArgumentException("Boee darf nicht langsamer als die mittlere Windgeschwindigkeit sein.");
        }
    }

    private static void requireFinite(String name, double value) {
        if (!Double.isFinite(value)) throw new IllegalArgumentException(name + " muss endlich sein.");
    }

    private static void requireRange(String name, double value, double min, double max) {
        requireFinite(name, value);
        if (value < min || value > max) {
            throw new IllegalArgumentException(name + " muss zwischen " + min + " und " + max + " liegen.");
        }
    }
}
