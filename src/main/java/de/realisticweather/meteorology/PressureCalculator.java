package de.realisticweather.meteorology;

import de.realisticweather.config.SimulationConfig;

/** Glaettet den regionalen Luftdruck gegen einen extern bestimmten Ziel-/Umgebungsdruck. */
public final class PressureCalculator {
    public double calculate(double previousPressureHpa, double targetPressureHpa,
                            double elapsedHours, SimulationConfig config) {
        range(previousPressureHpa, 800, 1_200, "previousPressureHpa");
        range(targetPressureHpa, 800, 1_200, "targetPressureHpa");
        if (!Double.isFinite(elapsedHours) || elapsedHours < 0) throw new IllegalArgumentException("elapsedHours muss >= 0 sein.");
        if (config == null) throw new IllegalArgumentException("config darf nicht null sein.");
        double alpha = 1.0 - Math.pow(1.0 - config.pressureResponsePerHour(), elapsedHours);
        return previousPressureHpa + (targetPressureHpa - previousPressureHpa) * alpha;
    }

    public PressureSystemType classify(double pressureHpa, double referencePressureHpa, SimulationConfig config) {
        range(pressureHpa, 800, 1_200, "pressureHpa");
        range(referencePressureHpa, 800, 1_200, "referencePressureHpa");
        if (config == null) throw new IllegalArgumentException("config darf nicht null sein.");
        double difference = pressureHpa - referencePressureHpa;
        if (difference >= config.pressureSystemThresholdHpa()) return PressureSystemType.HIGH;
        if (difference <= -config.pressureSystemThresholdHpa()) return PressureSystemType.LOW;
        return PressureSystemType.NEUTRAL;
    }

    private static void range(double v, double min, double max, String n) {
        if (!Double.isFinite(v) || v < min || v > max) throw new IllegalArgumentException(n + " ausserhalb des gueltigen Bereichs.");
    }
}
