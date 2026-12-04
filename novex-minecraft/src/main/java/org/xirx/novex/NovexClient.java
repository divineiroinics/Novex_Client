package org.xirx.novex;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Client-side entry point; the desktop launcher remains the existing Rust/Freya application. */
public final class NovexClient implements ClientModInitializer {
    public static final String MOD_ID = "novex";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    private static KeyMapping openMenuKey;

    @Override
    public void onInitializeClient() {
        NovexModules.initialize();

        KeyMapping.Category category = KeyMapping.Category.register(
                ResourceLocation.fromNamespaceAndPath(MOD_ID, "main"));
        openMenuKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.novex.open_menu",
                InputConstants.Type.KEYSYM,
                InputConstants.KEY_RIGHT_SHIFT,
                category
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenuKey.consumeClick()) {
                if (client.player != null) {
                    client.gui.setScreen(new NovexScreen(client.gui.screen()));
                }
            }
        });

        var installedPerformanceMods = NovexPerformanceMods.installed();
        LOGGER.info("NOVEX Minecraft initialized. {} performance mods detected.",
                installedPerformanceMods.size());
        installedPerformanceMods.forEach(mod ->
                LOGGER.info("Detected {} {} ({})",
                        mod.definition().name(), mod.version(), mod.definition().area()));
    }
}
