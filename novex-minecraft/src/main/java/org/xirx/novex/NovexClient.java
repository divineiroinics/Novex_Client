package org.xirx.novex;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Client-side entry point; the desktop launcher remains the existing Rust/Freya application. */
public final class NovexClient implements ClientModInitializer {
    public static final String MOD_ID = "novex";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    private static KeyBinding openMenuKey;

    @Override
    public void onInitializeClient() {
        NovexModules.initialize();
        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.novex.open_menu",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "category.novex"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenuKey.wasPressed()) {
                if (client.currentScreen == null) client.setScreen(new NovexScreen(null));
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
