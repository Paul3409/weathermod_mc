package de.realisticweather.config;

/**
 * Framework-unabhaengige Parameter der Wetter-Simulation.
 * Alle Werte sind bewusst zentral und unveraenderlich konfigurierbar.
 */
public record SimulationConfig(
        double temperatureLapseRateCelsiusPerKm,
        double dailyTemperatureAmplitudeCelsius,
        double temperatureResponsePerHour,
        double humidityResponsePerHour,
        double pressureResponsePerHour,
        double pressureSystemThresholdHpa,
        double pressureGradientWindScale,
        double windResponsePerHour,
        double gustFactor,
        double rainHumidityThresholdPercent,
        double heavyRainHumidityThresholdPercent,
        double snowTemperatureThresholdCelsius) {

    public SimulationConfig {
        positive("temperatureLapseRateCelsiusPerKm", temperatureLapseRateCelsiusPerKm);
        nonNegative("dailyTemperatureAmplitudeCelsius", dailyTemperatureAmplitudeCelsius);
        unitInterval("temperatureResponsePerHour", temperatureResponsePerHour);
        unitInterval("humidityResponsePerHour", humidityResponsePerHour);
        unitInterval("pressureResponsePerHour", pressureResponsePerHour);
        positive("pressureSystemThresholdHpa", pressureSystemThresholdHpa);
        positive("pressureGradientWindScale", pressureGradientWindScale);
        unitInterval("windResponsePerHour", windResponsePerHour);
        if (!Double.isFinite(gustFactor) || gustFactor < 1.0) throw new IllegalArgumentException("gustFactor muss mindestens 1 sein.");
        range("rainHumidityThresholdPercent", rainHumidityThresholdPercent, 0, 100);
        range("heavyRainHumidityThresholdPercent", heavyRainHumidityThresholdPercent, 0, 100);
        if (heavyRainHumidityThresholdPercent < rainHumidityThresholdPercent) {
            throw new IllegalArgumentException("Schwelle fuer Starkregen muss mindestens so hoch wie die Regenschwelle sein.");
        }
        if (!Double.isFinite(snowTemperatureThresholdCelsius)) throw new IllegalArgumentException("snowTemperatureThresholdCelsius muss endlich sein.");
    }

    public static SimulationConfig defaults() {
        return new SimulationConfig(
                6.5, 5.0, 0.20, 0.15, 0.08, 5.0,
                0.9, 0.25, 1.45, 82.0, 94.0, 1.5);
    }

    private static void positive(String n, double v) {
        if (!Double.isFinite(v) || v <= 0) throw new IllegalArgumentException(n + " muss groesser 0 sein.");
    }
    private static void nonNegative(String n, double v) {
        if (!Double.isFinite(v) || v < 0) throw new IllegalArgumentException(n + " darf nicht negativ sein.");
    }
    private static void unitInterval(String n, double v) {
        range(n, v, 0, 1);
    }
    private static void range(String n, double v, double min, double max) {
        if (!Double.isFinite(v) || v < min || v > max) throw new IllegalArgumentException(n + " ausserhalb des erlaubten Bereichs.");
    }
}
