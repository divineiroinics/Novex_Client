package org.xirx.novex;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;

/** Loader-neutral registry shared by loader adapters and NOVEX screens. */
public final class NovexModules {
    public enum Category { COMBAT, HUD, VISUAL, PERFORMANCE, UTILITY, CHAT }

    public record ModuleDefinition(String id, String displayName, Category category, boolean enabledByDefault) {
        public ModuleDefinition {
            if (id == null || !id.matches("[a-z0-9_.-]+")) throw new IllegalArgumentException("Invalid module id: " + id);
            Objects.requireNonNull(displayName, "displayName");
            Objects.requireNonNull(category, "category");
        }
    }

    private static final Map<String, ModuleDefinition> DEFINITIONS = new LinkedHashMap<>();
    private static final Map<String, Boolean> ENABLED = new LinkedHashMap<>();
    private static boolean initialized;

    private NovexModules() {}

    public static synchronized void initialize() {
        if (initialized) return;
        register(new ModuleDefinition("novex.hud", "NOVEX HUD", Category.HUD, true));
        register(new ModuleDefinition("novex.performance", "Performance Helpers", Category.PERFORMANCE, false));
        register(new ModuleDefinition("novex.combat", "Combat Utilities", Category.COMBAT, false));
        register(new ModuleDefinition("novex.visual", "Visual Enhancements", Category.VISUAL, false));
        register(new ModuleDefinition("novex.chat", "Chat Utilities", Category.CHAT, false));
        initialized = true;
        NovexConfig.loadModules().forEach((id, enabled) -> {
            if (DEFINITIONS.containsKey(id)) ENABLED.put(id, enabled);
        });
    }

    public static synchronized void register(ModuleDefinition definition) {
        Objects.requireNonNull(definition, "definition");
        if (DEFINITIONS.putIfAbsent(definition.id(), definition) != null) {
            throw new IllegalStateException("Duplicate NOVEX module: " + definition.id());
        }
        ENABLED.put(definition.id(), definition.enabledByDefault());
    }

    public static synchronized Collection<ModuleDefinition> all() {
        return Collections.unmodifiableCollection(DEFINITIONS.values());
    }

    public static synchronized boolean isEnabled(String id) {
        requireKnown(id);
        return ENABLED.get(id);
    }

    public static synchronized void setEnabled(String id, boolean enabled) {
        requireKnown(id);
        ENABLED.put(id, enabled);
        NovexConfig.saveModules(snapshot());
    }

    public static synchronized Map<String, Boolean> snapshot() {
        return Collections.unmodifiableMap(new TreeMap<>(ENABLED));
    }

    public static synchronized void applyProfile(Map<String, Boolean> profile) {
        Objects.requireNonNull(profile, "profile");
        profile.forEach((id, enabled) -> {
            if (DEFINITIONS.containsKey(id)) ENABLED.put(id, Boolean.TRUE.equals(enabled));
        });
        NovexConfig.saveModules(snapshot());
    }

    private static void requireKnown(String id) {
        if (!DEFINITIONS.containsKey(id)) throw new IllegalArgumentException("Unknown NOVEX module: " + id);
    }
}
