package org.xirx.novex;

import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Client-side entry point. Keep launcher concerns out of this runtime module:
 * the desktop launcher remains the existing Rust/Freya application.
 */
public final class NovexClient implements ClientModInitializer {
    public static final String MOD_ID = "novex";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitializeClient() {
        NovexModules.initialize();

        var installedPerformanceMods = NovexPerformanceMods.installed();
        LOGGER.info("NOVEX Minecraft initialized. {} performance mods detected.",
                installedPerformanceMods.size());
        installedPerformanceMods.forEach(mod ->
                LOGGER.info("Detected {} {} ({})",
                        mod.definition().name(),
                        mod.version(),
                        mod.definition().area()));
    }
}
