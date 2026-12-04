package org.xirx.novex;

import net.fabricmc.loader.api.FabricLoader;

import java.util.List;

/**
 * Runtime inventory of common performance/rendering mods.
 *
 * This detects what is actually installed in the current instance. It does
 * not download, bundle, or claim compatibility for mods that are absent.
 */
public final class NovexPerformanceMods {
    public enum Area {
        RENDERING,
        SHADERS,
        GAME_LOGIC,
        MEMORY,
        CULLING,
        NETWORK,
        CLIENT_TICK
    }

    public record KnownMod(String id, String name, Area area, String purpose) {}
    public record InstalledMod(KnownMod definition, String version) {}

    private static final List<KnownMod> CATALOG = List.of(
            new KnownMod("sodium", "Sodium", Area.RENDERING, "Rendering optimization"),
            new KnownMod("iris", "Iris", Area.SHADERS, "Shader pipeline"),
            new KnownMod("lithium", "Lithium", Area.GAME_LOGIC, "Game logic optimization"),
            new KnownMod("ferritecore", "FerriteCore", Area.MEMORY, "Memory usage reduction"),
            new KnownMod("immediatelyfast", "ImmediatelyFast", Area.RENDERING, "Immediate-mode rendering optimization"),
            new KnownMod("entityculling", "Entity Culling", Area.CULLING, "Skip rendering hidden entities"),
            new KnownMod("modernfix", "ModernFix", Area.MEMORY, "Memory and loading optimizations"),
            new KnownMod("dynamic_fps", "Dynamic FPS", Area.CLIENT_TICK, "Reduce idle client resource use"),
            new KnownMod("c2me", "C2ME", Area.GAME_LOGIC, "Chunk and world-generation concurrency"),
            new KnownMod("krypton", "Krypton", Area.NETWORK, "Network stack optimization"),
            new KnownMod("noisium", "Noisium", Area.GAME_LOGIC, "World-generation performance"),
            new KnownMod("enhanced_bes", "Enhanced Block Entities", Area.RENDERING, "Block-entity rendering optimization")
    );

    private NovexPerformanceMods() {}

    public static List<KnownMod> catalog() {
        return CATALOG;
    }

    public static List<InstalledMod> installed() {
        FabricLoader loader = FabricLoader.getInstance();
        return CATALOG.stream()
                .filter(mod -> loader.isModLoaded(mod.id()))
                .map(mod -> new InstalledMod(
                        mod,
                        loader.getModContainer(mod.id())
                                .map(container -> container.getMetadata().getVersion().getFriendlyString())
                                .orElse("unknown")
                ))
                .toList();
    }

    public static List<KnownMod> missing() {
        FabricLoader loader = FabricLoader.getInstance();
        return CATALOG.stream().filter(mod -> !loader.isModLoaded(mod.id())).toList();
    }
}
