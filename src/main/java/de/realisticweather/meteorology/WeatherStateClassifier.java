package de.realisticweather.meteorology;

/**
 * Wendet eine zeitliche Hysterese auf den aus Messwerten abgeleiteten
 * Wetterzustand an. Eine Verschlechterung wird sofort uebernommen;
 * eine Beruhigung erst, wenn der aktuelle Zustand lange genug bestand.
 *
 * Der Aufrufer verwaltet ticksInPreviousState und erhoeht ihn pro
 * Simulationsschritt. Dadurch bleibt diese Klasse zustandslos und testbar.
 */
public final class WeatherStateClassifier {

    private WeatherStateClassifier() {
    }

    /**
     * @param previousState bisheriger Zustand; null bei der Initialisierung
     * @param candidateState aus Messwerten abgeleiteter Zielzustand
     * @param ticksInPreviousState Anzahl der Ticks im bisherigen Zustand
     * @param minimumHoldTicks Mindestdauer, bevor eine Beruhigung erlaubt ist
     */
    public static WeatherState applyHysteresis(WeatherState previousState,
                                               WeatherState candidateState,
                                               int ticksInPreviousState,
                                               int minimumHoldTicks) {
        if (candidateState == null) {
            throw new IllegalArgumentException("candidateState darf nicht null sein.");
        }
        if (ticksInPreviousState < 0) {
            throw new IllegalArgumentException("ticksInPreviousState darf nicht negativ sein.");
        }
        if (minimumHoldTicks < 0) {
            throw new IllegalArgumentException("minimumHoldTicks darf nicht negativ sein.");
        }
        if (previousState == null || candidateState == previousState) {
            return candidateState;
        }

        // Staerkere Wetterlagen werden sofort aktiv.
        if (candidateState.severity() > previousState.severity()) {
            return candidateState;
        }

        // Gleich schwere Wechsel (z.B. Regen zu Schnee) sind keine Beruhigung.
        if (candidateState.severity() == previousState.severity()) {
            return candidateState;
        }

        // Schwächere Wetterlagen erst nach einer Mindesthaltezeit zulassen.
        return ticksInPreviousState >= minimumHoldTicks ? candidateState : previousState;
    }
}
