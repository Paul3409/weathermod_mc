package de.realisticweather.meteorology;

import de.realisticweather.config.SimulationConfig;

/**
 * Leitet einen Wetterkandidaten aus den Atmosphaerenwerten ab.
 * Die zeitliche Hysterese wird anschliessend durch WeatherStateClassifier
 * angewendet, damit Messwertberechnung und Zustandsuebergang getrennt bleiben.
 */
public final class WeatherStateCalculator {

    public WeatherState determine(double temperatureCelsius, double humidityPercent,
                                  double pressureHpa, double precipitationIntensity,
                                  SimulationConfig config) {
        if (!Double.isFinite(temperatureCelsius) || !Double.isFinite(humidityPercent)
                || humidityPercent < 0 || humidityPercent > 100
                || !Double.isFinite(pressureHpa) || pressureHpa < 800 || pressureHpa > 1_200
                || !Double.isFinite(precipitationIntensity) || precipitationIntensity < 0
                || config == null) {
            throw new IllegalArgumentException("Ungueltige Wetterdaten.");
        }

        if (precipitationIntensity > 0.15
                && humidityPercent >= config.rainHumidityThresholdPercent()) {
            if (temperatureCelsius <= config.snowTemperatureThresholdCelsius()) {
                return WeatherState.SNOW;
            }
            if (precipitationIntensity > 0.75
                    && humidityPercent >= config.heavyRainHumidityThresholdPercent()) {
                return WeatherState.HEAVY_RAIN;
            }
            return WeatherState.RAIN;
        }

        if (humidityPercent >= config.heavyRainHumidityThresholdPercent() - 3.0
                && pressureHpa < 995.0 && temperatureCelsius > 8.0) {
            return WeatherState.THUNDERSTORM;
        }
        if (humidityPercent >= 88.0) return WeatherState.OVERCAST;
        if (humidityPercent >= 68.0) return WeatherState.CLOUDY;
        return WeatherState.CLEAR;
    }
}
