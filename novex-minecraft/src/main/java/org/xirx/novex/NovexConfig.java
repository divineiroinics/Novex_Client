package org.xirx.novex;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Map;
import java.util.TreeMap;

/**
 * Small, versioned JSON config store. Writes are staged and atomically moved
 * where supported so a crash cannot leave a half-written settings file.
 */
public final class NovexConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path ROOT = FabricLoader.getInstance().getConfigDir().resolve("novex");
    private static final Path SETTINGS = ROOT.resolve("settings.json");
    private static final int SCHEMA_VERSION = 1;

    private NovexConfig() {}

    public static synchronized Map<String, Boolean> loadModules() {
        if (!Files.isRegularFile(SETTINGS)) return Map.of();
        try {
            JsonObject root = GSON.fromJson(Files.readString(SETTINGS, StandardCharsets.UTF_8), JsonObject.class);
            if (root == null || !root.has("schema") || root.get("schema").getAsInt() != SCHEMA_VERSION
                    || !root.has("modules") || !root.get("modules").isJsonObject()) {
                NovexClient.LOGGER.warn("Ignoring invalid or unsupported NOVEX settings file: {}", SETTINGS);
                return Map.of();
            }
            Map<String, Boolean> result = new TreeMap<>();
            for (var entry : root.getAsJsonObject("modules").entrySet()) {
                if (entry.getValue().isJsonPrimitive() && entry.getValue().getAsJsonPrimitive().isBoolean()) {
                    result.put(entry.getKey(), entry.getValue().getAsBoolean());
                }
            }
            return result;
        } catch (Exception exception) {
            NovexClient.LOGGER.error("Could not read NOVEX settings; using defaults", exception);
            return Map.of();
        }
    }

    public static synchronized void saveModules(Map<String, Boolean> modules) {
        JsonObject root = new JsonObject();
        root.addProperty("schema", SCHEMA_VERSION);
        JsonObject values = new JsonObject();
        new TreeMap<>(modules).forEach(values::addProperty);
        root.add("modules", values);
        writeAtomically(SETTINGS, GSON.toJson(root));
    }

    public static synchronized Path exportProfile(String profileName, Map<String, Boolean> modules) throws IOException {
        String safeName = profileName == null ? "" : profileName.trim();
        if (!safeName.matches("[A-Za-z0-9 _-]{1,40}")) {
            throw new IllegalArgumentException("Profile name must be 1-40 letters, numbers, spaces, _ or -.");
        }
        Path profiles = ROOT.resolve("profiles");
        Files.createDirectories(profiles);
        Path target = profiles.resolve(safeName.replace(' ', '_') + ".json");
        JsonObject root = new JsonObject();
        root.addProperty("schema", SCHEMA_VERSION);
        root.addProperty("name", safeName);
        JsonObject values = new JsonObject();
        new TreeMap<>(modules).forEach(values::addProperty);
        root.add("modules", values);
        Files.writeString(target, GSON.toJson(root), StandardCharsets.UTF_8);
        return target;
    }

    public static synchronized Map<String, Boolean> importProfile(Path profile) throws IOException {
        Path normalized = profile.toAbsolutePath().normalize();
        JsonObject root = GSON.fromJson(Files.readString(normalized, StandardCharsets.UTF_8), JsonObject.class);
        if (root == null || !root.has("schema") || root.get("schema").getAsInt() != SCHEMA_VERSION
                || !root.has("modules") || !root.get("modules").isJsonObject()) {
            throw new IOException("Invalid or unsupported NOVEX profile.");
        }
        Map<String, Boolean> result = new TreeMap<>();
        for (var entry : root.getAsJsonObject("modules").entrySet()) {
            if (entry.getValue().isJsonPrimitive() && entry.getValue().getAsJsonPrimitive().isBoolean()) {
                result.put(entry.getKey(), entry.getValue().getAsBoolean());
            }
        }
        return result;
    }

    private static void writeAtomically(Path target, String contents) {
        try {
            Files.createDirectories(ROOT);
            Path staged = target.resolveSibling(target.getFileName() + ".tmp");
            Files.writeString(staged, contents, StandardCharsets.UTF_8);
            try {
                Files.move(staged, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (IOException atomicMoveUnavailable) {
                Files.move(staged, target, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException exception) {
            NovexClient.LOGGER.error("Could not save NOVEX settings", exception);
        }
    }
}
