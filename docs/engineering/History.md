# ZeroMods Core 0.1.6 | Revision and consumer history

[Documentation index](index.md) · [Build matrix](Operations.md) · [Interface reference](Interfaces.md)

## Compatibility

The 0.1.6 source revision `ce0d36dc78561711b8183ccca471fa791b1c9a85` directly extends upstream 0.1.5 at `ba8da651cb4c7bd19687e43c28c871a400e684e7`. This is a one-commit API change. Version 0.1.5 provides a six-argument `TutorialScreen` constructor at lines 33-39 of each hosted adapter. The newer version keeps that constructor, adds a seventh `GuideLink` argument and renders the optional action at lines 34-46 and 88-90. The new class is in `minecraft-common/src/main/java/com/zeromods/core/client/GuideLink.java:14-42`.

| Source revision | Evidence and change |
|---|---|
| September 12 development material | The archived 0.1.0 build used `verifyCore` and Maven publication (`build.gradle:1-15 at 0.1.0`). The older validation record covers NeoForge only. |
| v0.1.1 · bce9383 | Five adapters, with an earlier Field minimum of 0.1.1 (`README.md:20-32` at tag). |
| v0.1.2 · d11bfcb | Common resources included by each target, including `fabric-1.20.1/build.gradle:19`. The old five-category subject reports projectiles in its residual category (`fabric/MinecraftEntitySubject.java:16`). |
| Earlier base · 6e6053b | Version 0.1.3 adds list regression checks (`build.gradle:3,8-13`). The old `NetworkDirectory.java:34-43` does not enforce its stated loaded-node split restriction. |
| v0.1.4 · e028318 | The second contract task covers energy distribution (`build.gradle:14-19`). The extension guide at lines 79-83 covers equal budgets, pooled retries and deterministic allocation. |
| v0.1.5 · 4029611 | Six additional contract mains (`build.gradle:21-36`). Current split validation checks availability. Property writers run after full validation. The tutorial updates its page after advancing the clock. |
| Upstream base · ba8da65 | Version 0.1.5. The README adds a support section at 70-72. The guide still describes the original constructor (`docs/extension-guide.md:69`). |
| 0.1.6 source · ce0d36d | Version 0.1.6. Parent ba8da65. Adds the link class, modifies five screens, bumps version and updates two guides. The other library sources match the upstream base. |

## Composite consumers

These records describe revision-specific consumer pairings. The sources of a consumer, its declared range and its installed nested library can differ. The earlier pair consists of Field Emitters `615e209385fc` and Flux Pylons `7c2c1e6d971f`. Their `build.gradle:95-99` and `:131-135` specify [0.1.5,0.2.0) with preferred 0.1.5. Their `FieldTutorial.java:73` and `FluxTutorialScreen.java:80` still call the earlier constructor.

The following recorded development revisions require Core [0.1.6,0.2.0). In each pair the first location belongs to Field Emitters and the second to Flux Pylons. All ten call the new constructor (`FieldTutorial.java:74-76` and `FluxTutorialScreen.java:81-83`). Each project substitutes the matching sibling project in `settings.gradle:12-13` or `:6-7` on Fabric.

| Loader | Field revision | Flux revision | Build script lines | Runtime metadata lines |
|---|---|---|---|---|
| NeoForge 1.21.1 | b4df36b | 85f3145 | 95-99 and 131-135 | neoforge.mods.toml 30-34 in both |
| Forge 1.20.1 | 144059c | 1b2984e | 55-60 and 130-136 | mods.toml 30-34 in both |
| Forge 1.21.1 | 5a48299 | b07b19b | 86-102 and 98-111 | mods.toml 30-34 in both |
| Fabric 1.20.1 | 541b72a | 94493a5 | 36 and 47 | fabric.mod.json 33 and 36 |
| Fabric 1.21.1 | e5ab524 | 30122e1 | 36 and 47 | fabric.mod.json 33 and 36 |

Field calls `NodeIdentities` through `EmitterIdentities.java:17-38` and reconciles physical components in `ManagedFields.java:11-52,67-74`. The save name is `fieldemitters_core_networks`. `SettingsPatch.java:45-62` decodes NBT changes for `SettingsEdits`. `FieldClient.java:32-33` registers two recipe screens. `FilterListPanel.java:20-28` supplies an exception list style. `FieldRenderer.java:192` constructs a planar frame.

Flux delegates network identity to `ManagedNetwork` (`QFNetwork.java:29`) and retains `quantumflux_networks` (`QuantumFluxNetworkManager.java:29`). `QuantumPylonBlockEntity.java:6-7,260,275,311` invokes limited delivery, proportional allocation and equal-budget delivery. The shared library leaves block permissions, transfer side effects and game transport with those hosts.

An integration variant of Quantum-Flux extends the standalone baseline `c3c8f25`. Its modified `settings.gradle:12-13` includes Core, `build.gradle:557` declares an implementation dependency at 0.1.0 and `neoforge.mods.toml:29-33` requires [0.1.0,0.2.0). The integration energy wrappers forward at `FairEnergyDistributor.java:7` and `ProportionalEnergyAllocator.java:5`. The modified `FluxTutorialScreen.java:31` uses the older constructor. A separate adapter is a deployment requirement for this arrangement.

In the recorded Practical Craft layout, `settings.gradle:12-13` and `build.gradle:71-73` substitute a NeoForge sibling and request nested Core in [0.1.3,0.2.0), preferring 0.1.3. `neoforge.mods.toml:20-24` requires it on both sides. `JournalScreen.java:3-12` and `JournalTheme.java:3-6` use the fitted UI and theme. The build declaration alone does not identify the actual selected artifact.

## Contribution boundary

A shared change belongs in the Java source when it works with JDK types alone, in Minecraft common when it needs the game API on every target, and in a loader project when mappings or event signatures differ. Consumer-specific gameplay, screens, saved keys and protocols stay in the mod. Matching source versions and [contract checks](Validation.md) precede the game-level release checks. The existing immutable release rule requires a fresh library version for changed code (`README.md:34,78-90` at `ce0d36d`).
