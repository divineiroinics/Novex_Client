# NOVEX Minecraft architecture

This document describes the intended in-game architecture. It is a target design, not a claim that every layer is already implemented.

## Runtime architecture

```mermaid
flowchart TB
    LAUNCHER["Existing NOVEX desktop launcher\nRust + Freya — preserved"]
    UPDATER["Launcher update + content delivery"]
    FABRIC["NOVEX Minecraft adapter\nFabric 26.3 first"]
    CORE["Loader-neutral NOVEX core\nmodules • settings • profiles • events"]
    UI["NOVEX in-game interface\nmodule browser • settings • HUD editor"]
    FEATURES["Feature modules\nHUD • visuals • PvP utilities • chat • performance"]
    MC["Minecraft client"]
    MODS["Other installed mods\nSodium • Iris • Lithium • etc."]
    LAUNCHER --> UPDATER
    UPDATER --> FABRIC
    FABRIC <--> CORE
    CORE <--> UI
    CORE <--> FEATURES
    FABRIC <--> MC
    MC <--> MODS
    FEATURES --> MC
```

## Runtime boundaries

- The desktop launcher remains the existing Rust/Freya application. The Minecraft runtime is a separate client-side component.
- The first adapter targets Fabric. Forge, NeoForge and Quilt require their own loader integration and compatibility tests.
- Feature modules must use public Minecraft/loader APIs where possible and avoid invasive mixins unless a feature genuinely requires them.
- Compatibility is tested feature-by-feature with a supported-mod matrix. Sodium, Iris and Lithium are priority targets, not guaranteed compatible merely because they appear in this diagram.
- A Rust native optimization library is not part of the current runtime foundation. It should only be introduced for measured hot paths where native code provides a demonstrable benefit; otherwise JNI adds deployment and crash risk without improving FPS.
- Vanilla cannot load a normal Fabric mod. Vanilla support therefore needs a separately defined launcher/content strategy, not a fake loader badge.

## Delivery gates

1. A reproducible Fabric 26.3 build and launch.
2. Persistent module settings, profiles and keybinds.
3. Searchable NOVEX module screen and HUD editor.
4. Feature implementations with safe defaults and compatibility tests.
5. Loader adapters, version matrix, diagnostics and signed update delivery.

Each gate must be built and tested before it is described as complete.
