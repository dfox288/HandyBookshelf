# Handy Bookshelf - Fabric Mod

## Project Overview

A Fabric mod that adds enchantment glint overlays and name tags to chiseled bookshelves. Books with enchantments get a glint effect, and custom-named or written books display their name as a floating tag.

## Tech Stack

- **Minecraft**: 26.4-rc-1 (unobfuscated — no mappings needed)
- **Fabric Loader**: 0.20.1
- **Fabric API**: 0.169.1+26.4
- **Fabric Loom**: 1.19.7 (Gradle 9.9.3)
- **Java**: 25
- **YACL**: 3.9.11+26.4-fabric (soft dependency, via Modrinth Maven `maven.modrinth:yacl`)
- **ModMenu**: 22.0.0-beta.2 (soft dependency)

## Build

```bash
cd /Users/dfox/Development/minecraft/HandyBookshelf && ./gradlew build
cd /Users/dfox/Development/minecraft/HandyBookshelf && ./gradlew runClient
cd /Users/dfox/Development/minecraft/HandyBookshelf && ./gradlew genSources
```

Always prefix commands with `cd /path &&` so they auto-approve via permission rules.

## Project Structure

Uses `splitEnvironmentSourceSets()`:
- `src/main/` — shared code (client + server)
- `src/client/` — client-only code (rendering, config screen)

Package: `dev.handy.mods.handybookshelf` (mod-id: `handybookshelf`)

## Dependencies

YACL and ModMenu are **soft dependencies** — `compileOnly`/`localRuntime` in build.gradle. The mod works without them. Config screen code checks `FabricLoader.getInstance().isModLoaded("yet_another_config_lib_v3")` at runtime.

Maven repos:
- `https://maven.terraformersmc.com/` — ModMenu
- `https://api.modrinth.com/maven` — YACL (artifact: `maven.modrinth:yacl`)

## Config

YACL config screen with options for:
- Enable/disable enchantment glint
- Enable/disable name tags
- Name tag render range (1-16 blocks)
- Name tag scale (50-200%)

Config class: `HandyBookshelfConfig` — JSON file at `config/handybookshelf.json` (with one-shot migration from the legacy `config/handybookshelves.json` path on first launch).

## Client game tests

`./gradlew runClientGameTest` (with `JAVA_HOME` on JDK 25) launches a real client in a fresh world and
runs `src/gametest` (never shipped), saving screenshots to `build/run/clientGameTest/screenshots/`.
Run it on every Minecraft port: it caught 26.4 breaks that compiled clean and passed `audit_mixins.py`.

