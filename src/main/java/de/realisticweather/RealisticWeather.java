package de.realisticweather;

import de.realisticweather.core.RealisticWeatherConstants;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Haupteinstiegspunkt der Mod "Realistic Weather".
 * <p>
 * Registriert den Mod-Lifecycle-Listener. Gameplay-Event-Handler werden
 * bei Bedarf separat auf dem NeoForge-Game-Event-Bus registriert.
 */
@Mod(RealisticWeatherConstants.MOD_ID)
public final class RealisticWeather {

    private static final Logger LOGGER = LoggerFactory.getLogger(RealisticWeather.class);

    public RealisticWeather(IEventBus modEventBus) {
        LOGGER.info("Realistic Weather: Initialisierung");

        modEventBus.addListener(this::onCommonSetup);
    }

    private void onCommonSetup(final FMLCommonSetupEvent event) {
        LOGGER.info("Realistic Weather: Common Setup abgeschlossen.");
    }
}
