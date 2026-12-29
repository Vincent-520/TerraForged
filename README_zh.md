# TerraForged（Minecraft 26.4.1 移植版）

[English](README.md) | 简体中文

TerraForged 是一款适用于 Minecraft Java 版的地形生成模组。本 `26.x` 分支基于上游官方仓库 `TerraForged/TerraForged` 的 `mc/1.21.x` 重制版，移植并适配至 **Minecraft 26.4.1**（同时支持 **Fabric** 和 **NeoForge**）。

> 上游仓库：https://github.com/TerraForged/TerraForged/tree/mc/1.21.x  
> 仓库中原有的[验证记录](docs/validation.md)基于早期 1.21.1 构建；在 26.4.1 下双加载器均可正常构建，Fabric 客户端与内置服务端已实机通过创建世界与进图验证。

本仓库同时包含模组本体及其内置库（Engine、Noise2D、Cereal），来源与许可证见 [libraries/README.md](libraries/README.md)。

## 26.4.1 移植改动一览

- **版本与依赖升级（Java 25）**：
  - **Fabric**：`net.fabricmc.fabric-loom` `1.20.2`（非混淆版）、Fabric Loader `0.20.1`、Fabric API `0.170.1+26.4.1`、ModMenu `22.0.0-rc.3`（可选）。
  - **NeoForge**：ModDevGradle `2.0.152`、NeoForge `26.4.1.7-beta`。
  - Gradle 守护进程与编译目标均已切换至 **JDK 25**。
- **适配 26.4.1 新增生物群系（相对 1.21.11）**：
  - `minecraft:sulfur_caves`（26.2 硫磺洞穴）与 `minecraft:ice_caves`（26.4 冰洞）已显式接入 `CaveBiomes`。
  - `minecraft:dappled_forest`（26.3 斑驳森林）已接入 `StrathfallBiomes` / `StrathfallBiomeTable` 的温冷林带。
- **API 迁移与运行时修复**：
  - 适配世界生成、注册表、GUI 与特性放置等 API（`buildTerrain`、`createBiomes`、`createStructures`、`FeaturePlacer`、`NoiseColumn`、`GuiGraphicsExtractor`、`TextureResources`、`RegistryOps` / `HolderGetter.Provider` 等）。
  - 修复 `MixinWeatherEffectRenderer` 注入目标（改为 `ClientLevel.getPrecipitationAt`）。
  - `FeatureDecorator`、`BiomeVegetationManager`、`VanillaGen` 改为延迟初始化，以兼容 26.4.1 并行注册表加载。
  - 补全 `dimension_type/overworld.json` 的 26.4.1 必填字段（`has_ender_dragon_fight`、`default_clock`、`straw_bed_rule` 等）。
  - 修复 `WorldSettingsScreen` 中 SDL 左键事件判定（`event.isLeftMouse()`）以及无头 JVM 下打开预设文件夹按钮（改用系统命令）。
  - 修复 `Source.findBiomeHorizontal`，避免 `/locate biome` 跨出已模拟区域时在服务端主线程同步生成新区域导致卡死。
- **本地化**：新增简体中文语言文件（`zh_cn.json`）。

## 构建与运行

请安装 **JDK 25** 并使用仓库自带的 Gradle Wrapper。`gradle/gradle-daemon-jvm.properties` 已配置使用 JDK 25 运行 Gradle 并编译为 Java 25 字节码。首次构建会自动下载 Minecraft 与加载器依赖。

| 任务 | 命令 |
| --- | --- |
| 同时构建双端 | `bash gradlew build` |
| 仅构建 NeoForge | `bash gradlew buildNeoForge` |
| 仅构建 Fabric | `bash gradlew buildFabric` |
| 手动运行 NeoForge 数据生成 | `bash gradlew :NeoForge:runData -PdataOutput=/absolute/output/path` |
| 启动 NeoForge 客户端 | `bash gradlew :NeoForge:runClient` |
| 启动 NeoForge 服务端 | `bash gradlew :NeoForge:runServer` |
| 启动 Fabric 客户端 | `bash gradlew :Fabric:runClient` |
| 启动 Fabric 服务端 | `bash gradlew :Fabric:runServer` |

在 Windows PowerShell 中，请将 `bash gradlew` 替换为 `.\gradlew.bat`。

根工程为多子项目构建（包含 `NeoForge` 与 `Fabric`，共享代码位于根目录 `src`）。构建完成后两个独立 JAR 会输出至 `build/libs`：

- `TerraForged-fabric-26.4.1-0.4.0-alpha-1.jar`
- `TerraForged-neoforge-26.4.1-0.4.0-alpha-1.jar`

安装与你加载器对应的 JAR 即可。Fabric 端需要同时安装对应 **26.4.1** 的 Fabric API（`0.170.1+26.4.1` 或更高版本）。开发环境运行目录为 `run/neoforge-26.4.1` 和 `run/fabric-26.4.1`。独立服务端创建新世界时，请在 `server.properties` 中设置 `level-type=terraforged:normal`；客户端则在创建世界时选择 TerraForged 世界预设。

## 常见问题提示

- **`/locate biome`**：为了防止卡顿，当前只搜索玩家周围已模拟的区域；如查找 `terraforged:volcanic_wastes`（火山）提示附近没有，可以传送到远处探索新区域后再查询。
- **自定义预设**：可将用户预设 JSON 放入 `config/terraforged/presets/` 目录，在创建世界 → TerraForged 世界设置 → **预设** 标签页中选用（或点「文件夹」直接打开目录）。

## 手动检查

部分关键回归检查独立于默认构建流水线：

```sh
bash checks/storage/run.sh
bash checks/files/run.sh
FASTUTIL_JAR=/path/to/minecraft/fastutil.jar bash checks/libraries/run.sh
FASTUTIL_JAR=/path/to/minecraft/fastutil.jar bash checks/generations/run.sh
```

更多设计与性能说明见 [docs/research.md](docs/research.md)、[docs/compatibility.md](docs/compatibility.md) 与 [docs/performance.md](docs/performance.md)。
