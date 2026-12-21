package de.realisticweather;

import de.realisticweather.core.RealisticWeatherConstants;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Haupteinstiegspunkt der Mod "Realistic Weather".
 * <p>
 * In Phase 1 wird hier ausschliesslich das Grundgeruest angelegt:
 * Mod-Registrierung, Logging und die beiden NeoForge-Event-Busse
 * (Mod-Bus fuer Lifecycle-Events, Game-Bus fuer Gameplay-Events).
 * Die eigentliche Wetter-Engine folgt ab Phase 2.
 */
@Mod(RealisticWeatherConstants.MOD_ID)
public final class RealisticWeather {

    private static final Logger LOGGER = LoggerFactory.getLogger(RealisticWeather.class);

    public RealisticWeather(IEventBus modEventBus) {
        LOGGER.info("Realistic Weather: Initialisierung (Phase 1 - Grundgeruest)");

        modEventBus.addListener(this::onCommonSetup);

        // Registrierung auf dem Game-Event-Bus (fuer spaetere Tick-/Wetter-Events, Phase 2+).
        NeoForge.EVENT_BUS.register(this);
    }

    private void onCommonSetup(final FMLCommonSetupEvent event) {
        LOGGER.info("Realistic Weather: Common Setup abgeschlossen. Noch keine Wetterlogik aktiv.");
    }
}
