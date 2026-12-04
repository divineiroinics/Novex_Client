# NOVEX Minecraft implementation plan

## Product boundary

The NOVEX desktop launcher remains the existing One Client-derived Rust/Freya application. This project does not redesign or replace the desktop application. Work in this document concerns the Minecraft game process and the content the launcher installs into game instances.

NOVEX Minecraft is a separately versioned, client-side mod suite. It must not be confused with the launcher executable or with the existing NOVEX identity badge mod.

## Confirmed product requirements

- Recreate useful in-game functionality as NOVEX-owned modules; remove One Client-specific in-game implementations/branding where the replacement is ready.
- Preserve the familiar One Client-style screen layout where useful, but give it a modern dark NOVEX visual identity.
- NOVEX-branded main menu, loading experience, HUD, tab list, player nametag/skin area, settings and other in-game surfaces.
- Recommended feature presets, searchable module list, category navigation, per-module toggles and a central module manager.
- Individual module keybinds and a central keybind screen.
- HUD editor with drag-and-drop placement plus numeric position/scale controls.
- Multiple local profiles with import/export.
- PvP modules, rendering/performance improvements, and standard chat plus optional NOVEX chat features.
- Automatic and manual performance controls.
- Crash diagnostics, in-game error notifications and useful logs.
- No cosmetics at initial launch. Wardrobe is explicitly deferred.
- Maximum practical mod compatibility with a tested compatibility list.
- Loader targets requested: Fabric, Forge, NeoForge, Quilt and Vanilla.
- Version target: Minecraft 26.3 first, with older versions and future releases supported where the APIs/toolchains permit.
- Launcher updater and a Minecraft-content updater must coexist without replacing user-managed files or removing NOVEX changes.

## Repository findings (2026-12-05)

1. The desktop application is a Rust workspace with packages including oneclient_app, oneclient_core and oneclient_content. The app package is named oneclient_app and its UI is implemented with Freya. Preserve this application rather than rebuilding it as a Minecraft mod.
2. oneclient_content already has Modrinth/CurseForge project and modpack handling, plus XIRX bundle support. This is the natural launcher-side route for distributing a NOVEX mod suite.
3. The shared domain already distinguishes Vanilla, Forge, NeoForge, Quilt and Fabric as loader types. That does not imply that one mod jar can run on all those loaders.
4. The existing novex-badge-mod is a separate Fabric-oriented Java/Loom project. Its own compatibility documentation says Forge and NeoForge integrations are not implemented, Quilt is a compatibility route needing runtime verification, and Vanilla cannot load an ordinary mod jar.
5. The current launcher badge installer only installs that badge artifact for Fabric and Quilt. It is not the full NOVEX Minecraft client and should remain a separate feature.
6. The badge build script discovers Minecraft versions from the launcher's curated catalog and uses Java 25 for Minecraft 26+. The new mod suite must have its own explicit build matrix and compatibility tests; do not assume badge build coverage proves client-mod coverage.

## Architecture rules

- Keep the launcher executable and its existing desktop UI out of scope except for the minimal, separately reviewed integration needed to distribute/update NOVEX game content.
- Build NOVEX Minecraft as a separate mod suite with a shared feature/configuration layer and loader-specific adapters. Do not label a loader supported until its own artifact builds and launches in a real game instance.
- Keep loader-specific code isolated. Quilt's Fabric compatibility is not a substitute for native Forge or NeoForge artifacts. Vanilla support requires a separately designed mechanism and must not be advertised as a normal mod-loader build.
- Keep version-specific Minecraft API code behind version adapters or source sets. A single artifact should never claim compatibility across incompatible game APIs.
- Treat user configuration and user-managed mods as user data: back up/migrate carefully and never overwrite an unrelated file with a matching name.
- Make every module independently toggleable; defaults must be safe and performance-conscious.
- Do not add cosmetics/wardrobe in this milestone.

## Delivery gates

### Gate 0 — repository and compatibility audit
- Confirm the active launcher branch, existing bundle format, loader installation paths and mod directory rules.
- Inventory the current One Client-provided Minecraft features/mods in the actual release bundle.
- Map each requested feature to an existing compatible dependency, a NOVEX implementation, or an explicitly deferred item.
- Confirm exact Minecraft 26.3 mappings, Java toolchain, and each loader's published build toolchain before writing loader-specific code.

### Gate 1 — NOVEX mod foundation
- Establish the new mod-suite project and reproducible CI build.
- Implement shared config/profile serialization, safe migration, module registry, category/search metadata, keybind registry and diagnostics foundation.
- Deliver the first Fabric 26.3 development artifact and verify it in a real client.

### Gate 2 — first playable experience
- NOVEX branding, dark menu/settings screens, module manager, recommended presets, keybind screen, and a basic configurable HUD.
- Import/export profiles and crash/error reporting.
- Test with common third-party mods and record known conflicts.

### Gate 3 — PvP and performance
- Add individually configurable PvP and performance modules with clear compatibility boundaries.
- Benchmark against a clean baseline; do not claim FPS improvements without measurements.

### Gate 4 — loader and version expansion
- Add separate Forge and NeoForge implementations.
- Verify Quilt on actual Quilt Loader builds.
- Decide whether Vanilla can be supported safely; if no robust supported integration exists, mark Vanilla as launcher-only rather than falsely claiming in-game mod support.
- Expand older-version adapters and future-version CI as mappings and APIs become available.

### Gate 5 — launcher distribution and release
- Package the correct NOVEX artifacts into the launcher's existing content/bundle mechanism.
- Add a separate game-content update manifest and preserve user-managed files.
- Build, launch, and smoke-test every claimed loader/version combination before release.

## Release acceptance

A loader/version pair is supported only when:
1. Its artifact builds reproducibly in CI.
2. The launcher installs it into the correct instance without damaging user-managed content.
3. The game starts and reaches a world/menu without loader or mixin errors.
4. Core screens, module toggles, keybinds, HUD editing and profile persistence pass smoke tests.
5. Crash reporting and update/migration behavior are verified.
6. The compatibility list and release notes accurately state known limitations.

Status: Gate 0 repository inspection started. No Minecraft feature is marked complete until code and runtime tests exist.