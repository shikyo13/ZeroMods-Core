# ZeroMods Core 0.1.6 | Build, deployment and recovery

[Documentation index](index.md) · [Consumer revisions](History.md) · [Verification](Validation.md)

## Build environment

The wrapper selects Gradle 8.12 with a pinned SHA-256, distribution URL validation and a 10,000 ms timeout (`gradle/wrapper/gradle-wrapper.properties:1-8`). Plugin resolution includes the Gradle plugin portal and Fabric, Forge and NeoForge repositories. Foojay resolver convention 0.9.0 is configured at `settings.gradle:1-5`. The root uses Java 21 to compile release 17 in UTF-8. Gradle properties set a 2 GB heap, caching on and daemon off (`build.gradle:1-7`, `gradle.properties:1-3`). The root does not declare separate Java runtime libraries. Each adapter compiles the Java and Minecraft common trees from source.

| Adapter and toolchain | Build dependencies | Runtime metadata | Build and manifest references |
|---|---|---|---|
| Fabric 1.20.1, Java 17 | Loom 1.10.5, official mappings, Loader 0.19.5, Fabric API 0.92.6+1.20.1 | Minecraft 1.20.1, Loader ≥0.16.14, Java ≥17, Fabric API required | F20 build.gradle 1-17, fabric.mod.json 24-29 |
| Fabric 1.21.1, Java 21 | Loom 1.10.5, official mappings, Loader 0.19.5, Fabric API 0.116.17+1.21.1 | Minecraft 1.21.1, Loader ≥0.16.14, Java ≥21, Fabric API required | F21 build.gradle 1-17, fabric.mod.json 24-29 |
| Forge 1.20.1, Java 17 | LegacyForge ModDev 2.0.141, Forge 47.4.10 | JavaFML ≥47, Forge [47.4.10,48), Minecraft [1.20.1,1.20.2) | G20 build.gradle 1-14, mods.toml 1-22 |
| Forge 1.21.1, Java 21 | ForgeGradle 6.0.54, Forge 52.1.0, official mappings, reobfuscation off | JavaFML ≥52, Forge [52.1.0,53), Minecraft [1.21.1,1.21.2) | G21 build.gradle 1-17, mods.toml 1-22 |
| NeoForge 1.21.1, Java 21 | ModDev 2.0.141, NeoForge 21.1.206 | JavaFML ≥4, NeoForge [21.1.206,21.2), Minecraft [1.21.1,1.21.2) | N build.gradle 1-17, neoforge.mods.toml 1-22 |

JEI provides typed ghost targets. Its compile-only API is 15.20.0.129 for 1.20.1 and 19.21.0.247 for 1.21.1. Fabric selects the Fabric API artifact and the other builds select JEI common. EMI supplies drag handlers and a screen overlay. Its compile-only coordinates use 1.1.24 with the matching game suffix on all targets except Forge 1.21.1. The repositories are BlameJared for JEI and TerraformersMC for EMI (F20/F21 `build.gradle:19-29`, G20 `:16-26`, G21 `:19-28`, N `:19-29`). Neither browser is bundled by Core. Forge 1.20.1 and NeoForge declare optional client EMI ≥1.1.24 in manifest lines 24-30. Fabric entry points name both plugins but omit a minimum EMI version (`fabric.mod.json:13-29`).

Minecraft provides GUI, registry, NBT, rendering and logging classes. The UI uses LWJGL GLFW key constants. G21 restricts LWJGL resolution to Minecraft libraries (`build.gradle:14-17`). The shader bridge probes Iris or Oculus without a declared pin. Specific logging, GLFW and pack versions cannot be inferred from direct dependencies (`TutorialScreen.java:5-11,160-168`, `ShaderPackCompat.java:3-5,71-90`).

## Tasks and artifacts

| Command from the Core root | Purpose |
|---|---|
| `./gradlew :check` | Root contract mains, distinct from game integration |
| `./gradlew :fabric-1.20.1:build` or `./gradlew :fabric-1.21.1:build` | Matching prerequisite before the corresponding consumer's Loom remap |
| `./gradlew build --console=plain --max-workers=2` | Project build including loader outputs under each adapter's `build/libs/` |

The Windows wrapper is `gradlew.bat`. NeoForge defines client and headless server run configurations (`N/build.gradle:8-12`). The NeoForge run definitions belong to the loader project. The root Java check does not start those runs.

## Release and failure handling

The sibling directory name is `ZeroMods-Core`. [Consumer declarations](History.md) select a matching artifact by loader and game. The root jar is a library. Intended player installations of Field Emitters and Flux Pylons obtain Core through nested adapters. The earlier Quantum Flux development arrangement uses a separate matching Core mod. The same library identifier occurs on both game sides. The mod runs inside Minecraft. Each host chooses its configuration and persistent data keys.

The release procedure in `README.md:78-90` at `ce0d36d` requires one immutable version, one canonical adapter per target and a SHA-256 manifest outside source. Each nested Core jar in a joint release must match that target's reference hash and its peer consumer. A mismatch prevents that release. A complete integration record also includes dependency metadata, one compatible selected library, successful energy transfer and persisted network state after reload. Older compatible releases may retain earlier bundles. The root Java checks do not enforce the cross-artifact procedure.

When a constructor or class is missing, the first diagnostic is the [source revision matrix](History.md), followed by the composite substitution and embedded version range. Save loading errors require the original data and a matching decoder or explicit migration. The library has no automatic migration or restore service. A stale settings response needs a new authoritative snapshot. Invalid edit batches require corrected input. Rendering fallback and optional integrations are covered in [Client integration](Client.md).

## Rights

`LICENSE:1-6` reserves rights and grants no additional redistribution rights to shared code, dependencies, Minecraft assets or artwork. Archive tasks add the notice under `META-INF`. Generated Gradle launcher headers identify Apache-2.0 for those launchers. No additional license for external components is inferred.
