# Quasar MC changes to Sound Physics Perfected

Fork of [FalseMSP/SoundPhysicsPerfected](https://github.com/FalseMSP/SoundPhysicsPerfected) (MIT, © RedLifeDev).
Our work lives on the `quasar` branch; `Master` stays a clean copy of upstream.

Base: upstream branch `26.1` at `ec52156` ("fix #181", mod version 1.17.7, already includes the 26.3 Fabric port).

## 2026-12-07 — NeoForge 26.3 port
- Build: replaced Stonecutter + Architectury Loom (Fabric/NeoForge/Forge) with a single ModDevGradle build for **NeoForge 26.3.0.115** (same pin as quasar-mc). Gradle wrapper added (upstream doesn't commit it).
- Removed Fabric-only files: `fabric.mod.json`, `config/ModMenuIntegration.java`, Forge `mods.toml`, `versions/`, `stonecutter.gradle.kts`, `gradle/libs.versions.toml`.
- `SoundPhysicsPerfected.java`: NeoForge entry point only; config screen registered through `ModContainer` (`IConfigScreenFactory`).
- `SoundSystemMixin.java`: Stonecutter `>=26.3` branch made the only path (`getOrResolve`).
- `neoforge.mods.toml`: mixin config declared with `[[mixins]]`; mixins JSON without refmap (26.x is unobfuscated).
- Simple Voice Chat API is `compileOnly` (we don't ship SVC).
- CI: `.github/workflows/build.yml` builds and uploads the jar.

## 2026-12-07 — Less echo above ground
- `OpenALEffectsHandler.applyReverbToSource`: reverb strength, weighted strength and late-reverb strength are scaled by the share of rays that did **not** escape to open sky. Upstream only averaged over rays that hit blocks, so outdoors (ground + a few trees) sounded like a cave. Reverb is still one setting for the listener's spot, applied to all sounds (by design: player-cast rays).

## Planned
- Jukebox filter: one combined OpenAL filter (wall muffling × Quasium's old-speaker filter); Quasium stops setting/clearing filters when this mod is installed.
- Create contraptions/subs, LittleTiles partial blocks, our voice chat hooks.

## Pulling upstream fixes
Upstream source files still match ours except the files listed above, so most upstream fixes cherry-pick cleanly. Build-file changes upstream can be ignored.
