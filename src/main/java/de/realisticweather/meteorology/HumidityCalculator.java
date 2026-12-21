package de.realisticweather.meteorology;

import de.realisticweather.config.SimulationConfig;

/** Berechnet relative Feuchte unter Beruecksichtigung der temperaturabhaengigen Saettigung. */
public final class HumidityCalculator {
    /**
     * Die vorhandene Wasserdampfmenge wird naeherungsweise konstant gehalten:
     * relative Feuchte sinkt bei Erwaermung und steigt bei Abkuehlung.
     * moistureInputPercentPerHour modelliert z.B. Verdunstung/Niederschlagsnachschub.
     */
    public double calculate(double previousRelativeHumidityPercent, double previousTemperatureCelsius,
                            double newTemperatureCelsius, double moistureInputPercentPerHour,
                            double elapsedHours, SimulationConfig config) {
        range(previousRelativeHumidityPercent, 0, 100, "previousRelativeHumidityPercent");
        finite(previousTemperatureCelsius, "previousTemperatureCelsius");
        finite(newTemperatureCelsius, "newTemperatureCelsius");
        finite(moistureInputPercentPerHour, "moistureInputPercentPerHour");
        if (moistureInputPercentPerHour < 0) throw new IllegalArgumentException("Feuchtigkeitszufuhr darf nicht negativ sein.");
        if (!Double.isFinite(elapsedHours) || elapsedHours < 0) throw new IllegalArgumentException("elapsedHours muss >= 0 sein.");
        if (config == null) throw new IllegalArgumentException("config darf nicht null sein.");

        double saturationRatio = saturationVaporPressure(previousTemperatureCelsius)
                / saturationVaporPressure(newTemperatureCelsius);
        double thermodynamicHumidity = previousRelativeHumidityPercent * saturationRatio;
        double alpha = 1.0 - Math.pow(1.0 - config.humidityResponsePerHour(), elapsedHours);
        double adjusted = thermodynamicHumidity
                + moistureInputPercentPerHour * elapsedHours * alpha;
        return clamp(adjusted, 0.0, 100.0);
    }

    /** Magnus-Formel; Ergebnis ist nur fuer das Verhaeltnis relevant. */
    static double saturationVaporPressure(double temperatureCelsius) {
        double denominator = temperatureCelsius + 243.04;
        if (denominator <= 0) denominator = 0.01;
        return 6.1094 * Math.exp((17.625 * temperatureCelsius) / denominator);
    }

    private static double clamp(double v, double min, double max) { return Math.max(min, Math.min(max, v)); }
    private static void finite(double v, String n) { if (!Double.isFinite(v)) throw new IllegalArgumentException(n + " muss endlich sein."); }
    private static void range(double v, double min, double max, String n) {
        finite(v, n);
        if (v < min || v > max) throw new IllegalArgumentException(n + " ausserhalb des erlaubten Bereichs.");
    }
}
