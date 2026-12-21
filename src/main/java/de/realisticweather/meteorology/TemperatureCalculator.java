package de.realisticweather.meteorology;

import de.realisticweather.config.SimulationConfig;

/** Reine Temperaturberechnung ohne Minecraft-Abhaengigkeiten. */
public final class TemperatureCalculator {
    private static final double TWO_PI = Math.PI * 2.0;

    /**
     * @param meanTemperatureCelsius mittlere Basistemperatur inklusive Klima-/Saisonkorrektur
     * @param dayFraction Tagesphase in [0,1), 0 = Mitternacht
     * @param altitudeMeters Hoehe ueber Meeresspiegel
     * @param previousTemperatureCelsius Temperatur des vorherigen Simulationsschritts
     * @param elapsedHours seit dem vorherigen Schritt
     */
    public double calculate(double meanTemperatureCelsius, double dayFraction, double altitudeMeters,
                            double previousTemperatureCelsius, double elapsedHours, SimulationConfig config) {
        requireFinite(meanTemperatureCelsius, "meanTemperatureCelsius");
        requireFinite(altitudeMeters, "altitudeMeters");
        requireFinite(previousTemperatureCelsius, "previousTemperatureCelsius");
        requireNonNegative(elapsedHours, "elapsedHours");
        if (!Double.isFinite(dayFraction) || dayFraction < 0 || dayFraction >= 1) {
            throw new IllegalArgumentException("dayFraction muss in [0,1) liegen.");
        }
        if (config == null) throw new IllegalArgumentException("config darf nicht null sein.");

        // Tagesmaximum ca. 15 Uhr, Minimum ca. 3 Uhr; Mittelwert bleibt meanTemperature.
        double dailyCycle = Math.sin(TWO_PI * (dayFraction - 0.375));
        double target = meanTemperatureCelsius
                + config.dailyTemperatureAmplitudeCelsius() * dailyCycle
                - config.temperatureLapseRateCelsiusPerKm() * altitudeMeters / 1_000.0;
        double alpha = 1.0 - Math.pow(1.0 - config.temperatureResponsePerHour(), elapsedHours);
        return previousTemperatureCelsius + (target - previousTemperatureCelsius) * alpha;
    }

    private static void requireFinite(double v, String n) {
        if (!Double.isFinite(v)) throw new IllegalArgumentException(n + " muss endlich sein.");
    }
    private static void requireNonNegative(double v, String n) {
        requireFinite(v, n);
        if (v < 0) throw new IllegalArgumentException(n + " darf nicht negativ sein.");
    }
}
