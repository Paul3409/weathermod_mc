package de.realisticweather.meteorology;

import de.realisticweather.config.SimulationConfig;

/** Windmodell auf Basis eines horizontalen Druckgradienten. */
public final class WindCalculator {
    public record Wind(double speedMetersPerSecond, double directionDegrees, double gustMetersPerSecond) {
        public Wind {
            if (!Double.isFinite(speedMetersPerSecond) || speedMetersPerSecond < 0
                    || !Double.isFinite(directionDegrees) || directionDegrees < 0 || directionDegrees >= 360
                    || !Double.isFinite(gustMetersPerSecond) || gustMetersPerSecond < speedMetersPerSecond) {
                throw new IllegalArgumentException("Ungueltige Windwerte.");
            }
        }
    }

    /**
     * pressureGradientHpaPer100Km ist der Betrag des Gradienten; gradientDirectionDegrees
     * zeigt meteorologisch in die Richtung des fallenden Drucks (Richtung, in die der Wind weht).
     */
    public Wind calculate(double previousSpeedMetersPerSecond, double previousDirectionDegrees,
                          double pressureGradientHpaPer100Km, double gradientDirectionDegrees,
                          double elapsedHours, SimulationConfig config) {
        if (!Double.isFinite(previousSpeedMetersPerSecond) || previousSpeedMetersPerSecond < 0
                || !Double.isFinite(previousDirectionDegrees) || previousDirectionDegrees < 0 || previousDirectionDegrees >= 360
                || !Double.isFinite(pressureGradientHpaPer100Km) || pressureGradientHpaPer100Km < 0
                || !Double.isFinite(gradientDirectionDegrees) || gradientDirectionDegrees < 0 || gradientDirectionDegrees >= 360
                || !Double.isFinite(elapsedHours) || elapsedHours < 0 || config == null) {
            throw new IllegalArgumentException("Ungueltige Eingabe fuer Windberechnung.");
        }
        double targetSpeed = Math.min(60.0, pressureGradientHpaPer100Km * config.pressureGradientWindScale());
        double alpha = 1.0 - Math.pow(1.0 - config.windResponsePerHour(), elapsedHours);
        double speed = previousSpeedMetersPerSecond + (targetSpeed - previousSpeedMetersPerSecond) * alpha;
        double direction = normalize(previousDirectionDegrees
                + shortestAngle(previousDirectionDegrees, gradientDirectionDegrees) * alpha);
        double gust = Math.min(80.0, speed * config.gustFactor()
                + pressureGradientHpaPer100Km * 0.15);
        return new Wind(speed, direction, Math.max(speed, gust));
    }

    private static double shortestAngle(double from, double to) {
        return ((to - from + 540.0) % 360.0) - 180.0;
    }
    private static double normalize(double degrees) {
        double value = degrees % 360.0;
        return value < 0 ? value + 360.0 : value;
    }
}
