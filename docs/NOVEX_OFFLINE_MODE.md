# NOVEX Offline Mode

NOVEX offline mode is intended for a previously installed Minecraft profile when no network connection is available.

## What works offline

- Create and select a local/offline Minecraft username (3–16 ASCII letters, digits or underscores).
- Launch an already-installed profile without Microsoft authentication or token refresh.
- Use cached Minecraft and loader manifests and cached version metadata only.
- Use an already-installed Java runtime or discover a local system Java installation without downloading one.
- Keep local game settings, profiles, keybinds, HUD settings, mods and single-player worlds on disk.

## What must be prepared once while online

A profile must be fully installed and marked Ready before it can be launched offline. Its Minecraft/loader manifests, version metadata, libraries, assets, native files, mods and required Java runtime must already exist locally.

If any required files are missing, NOVEX stops with a specific offline-cache error instead of silently trying to download them.

## Unavailable while offline

- Microsoft sign-in, token refresh and account verification.
- Multiplayer services that require Microsoft/Minecraft authentication.
- Cloud sync, online mod downloads, modpack updates and remote social/party features.
- Installing or repairing a profile whose files are not already cached.

An offline account is not a Microsoft-authenticated account and does not grant access to authenticated multiplayer servers. It is intended for local single-player and other offline-capable gameplay.

## Current implementation scope

The launcher now has a cache-only launch path for offline accounts: it bypasses loader auto-updates, online manifest resolution, version-metadata downloads, game-file repair downloads and Java installation prompts/downloads. It requires a complete local installation. The offline auth, Minecraft, Java and core crates pass the dedicated GitHub Actions `cargo check`; the offline-account tests also pass. A real disconnected-network launch test on a prepared Minecraft profile is still required before this can be called release-ready.
