# TerraForged (Minecraft 26.4.1 Port)

English | [简体中文](README_zh.md)

TerraForged is a terrain generation mod for Minecraft Java Edition. This `26.x` branch is a port of the upstream `TerraForged/TerraForged` (`mc/1.21.x`) remake to **Minecraft 26.4.1** on **NeoForge** and **Fabric**.

> Upstream reference: https://github.com/TerraForged/TerraForged/tree/mc/1.21.x  
> The earlier [validation record](docs/validation.md) covers 1.21.1 builds. On 26.4.1, both loaders build cleanly and the Fabric client/integrated server has been tested in-game creating and loading a new world.

The repository contains the mod and its owned Engine, Noise2D and Cereal libraries. Library sources build locally; their origins and licenses are recorded in [libraries/README.md](libraries/README.md).

## What changed in this 26.4.1 port

- **Minecraft 26.4.1 & Java 25**:
  - Fabric: `net.fabricmc.fabric-loom` `1.20.2` (unobfuscated), Fabric Loader `0.20.1`, Fabric API `0.170.1+26.4.1`, ModMenu `22.0.0-rc.3` (optional).
  - NeoForge: ModDevGradle `2.0.152`, NeoForge `26.4.1.7-beta`.
  - Updated Gradle daemon and compilation target to **JDK 25**.
- **New 26.4.1 biomes integrated** (vs. 1.21.11):
  - `minecraft:sulfur_caves` (26.2) & `minecraft:ice_caves` (26.4) added explicitly to `CaveBiomes`.
  - `minecraft:dappled_forest` (26.3) integrated into the cool `FOREST` habitat in `StrathfallBiomes` / `StrathfallBiomeTable`.
- **API & runtime fixes for 26.4.1**:
  - Migrated worldgen, registry, GUI, and feature placement APIs (`buildTerrain`, `createBiomes`, `createStructures`, `FeaturePlacer`, `NoiseColumn`, `GuiGraphicsExtractor`, `TextureResources`, `RegistryOps` / `HolderGetter.Provider`, etc.).
  - Fixed `MixinWeatherEffectRenderer` target to `ClientLevel.getPrecipitationAt`.
  - Lazy-initialized `FeatureDecorator`, `BiomeVegetationManager`, and `VanillaGen` fluid picker for parallel registry loading.
  - Updated `dimension_type/overworld.json` with 26.4.1 required fields (`has_ender_dragon_fight`, `default_clock`, `straw_bed_rule`, etc.).
  - Fixed `WorldSettingsScreen` preset selection for SDL mouse input (`event.isLeftMouse()`) and headless folder opening (`explorer.exe` / `open` / `xdg-open`).
  - Fixed `Source.findBiomeHorizontal` so `/locate biome` skips un-simulated Strathfall regions instead of blocking the server thread.
- **Localization**: Added Simplified Chinese (`zh_cn.json`).

## Build and run

Use the checked-in Gradle wrapper with **JDK 25** installed. `gradle/gradle-daemon-jvm.properties` runs Gradle itself on JDK 25 and compiles with Java 25 bytecode. The first build downloads Minecraft and loader tooling.

| Task | Command |
| --- | --- |
| Both loaders | `bash gradlew build` |
| NeoForge build | `bash gradlew buildNeoForge` |
| Fabric build | `bash gradlew buildFabric` |
| Manual NeoForge data generation | `bash gradlew :NeoForge:runData -PdataOutput=/absolute/output/path` |
| NeoForge client | `bash gradlew :NeoForge:runClient` |
| NeoForge server | `bash gradlew :NeoForge:runServer` |
| Fabric client | `bash gradlew :Fabric:runClient` |
| Fabric server | `bash gradlew :Fabric:runServer` |

On Windows PowerShell, use `.\gradlew.bat` in place of `bash gradlew`.

The root project is one Gradle build with a `NeoForge` and a `Fabric` subproject; shared code lives in the root `src`. Both loader jars are written to `build/libs`:

- `TerraForged-fabric-26.4.1-0.4.0-alpha-1.jar`
- `TerraForged-neoforge-26.4.1-0.4.0-alpha-1.jar`

Install the artifact matching your loader. Fabric also requires Fabric API (`0.170.1+26.4.1` or newer for 26.4.1). Development runs use `run/neoforge-26.4.1` and `run/fabric-26.4.1`. For a new dedicated-server world, set `level-type=terraforged:normal` in `server.properties`; in the client, select the TerraForged world preset. Accept Minecraft's EULA before starting a server.

## Manual checks

Critical regression checks are separate from the build pipeline:

```sh
bash checks/storage/run.sh
bash checks/files/run.sh
FASTUTIL_JAR=/path/to/minecraft/fastutil.jar bash checks/libraries/run.sh
FASTUTIL_JAR=/path/to/minecraft/fastutil.jar bash checks/generations/run.sh
```

These checks cover cache ownership and binary datapack export. Storage checks use explicit stand-ins for external dependencies and do not validate Minecraft integration. Legacy visual and exploratory tests are excluded from normal builds.

See [target research](docs/research.md) for the version and loader decision and its evidence limitations, and [compatibility review](docs/compatibility.md) for findings and the manual mod matrix. See the [manual performance guide](docs/performance.md) for profiling and saved-world inspection tools. Extended modpack coverage and client/server behavior still require broader validation.
