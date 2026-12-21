package de.realisticweather.core;

/**
 * Zentrale, unveraenderliche Konstanten, die projektweit referenziert werden.
 * Bewusst als einzige Quelle der Wahrheit fuer die Mod-ID, damit sie nicht
 * an mehreren Stellen im Code dupliziert wird.
 */
public final class RealisticWeatherConstants {

    public static final String MOD_ID = "realisticweather";

    private RealisticWeatherConstants() {
        // Utility-Klasse, keine Instanzen.
    }
}
