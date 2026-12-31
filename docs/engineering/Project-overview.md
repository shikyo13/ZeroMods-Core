# ZeroMods Core 0.1.6

ZeroMods Core supplies reusable network, filter, energy, settings and client APIs for Minecraft mods. The owning mod decides when to run them, which world state is authoritative and how to authorize each request. The loader ID is `zeromodscore`.

[Documentation index](index.md) · [Editable architecture](Architecture.drawio) · [Integration examples](Integration.md) · [Build and release](Operations.md) · [Maintenance](Maintenance.md)

## Selecting an artifact

| Target | Runtime | Adapter modules |
| --- | --- | --- |
| Java domain library | Java 17 or later | Root project, independent of Minecraft |
| Minecraft 1.20.1 | Java 17 | `fabric-1.20.1` and `forge-1.20.1` |
| Minecraft 1.21.1 | Java 21 | `fabric-1.21.1`, `forge-1.21.1` and `neoforge-1.21.1` |

Every game adapter includes the shared Java sources, Minecraft helpers and common resources. A consumer needs its matching game and loader artifact. Field Emitters and Flux Pylons use nested Core adapters. An earlier standalone dependency arrangement requires a separate matching Core installation. The root Java artifact alone provides no game entry point.

Revision `ce0d36d` adds `GuideLink` and a seventh constructor argument to all five tutorial screens. The six-argument form still works. Its immediate parent `ba8da65` is the 0.1.5 line and lacks that optional API. The [compatibility guide](History.md) separates minimum versions, recorded consumer sources and installed artifacts.

## Integration boundaries

| Need | Core supplies | The host supplies |
| --- | --- | --- |
| Persistent networks | Membership and grants, load state, topology reconciliation and a level codec | Stable addresses, node IDs, observations, dirty marking and permission checks |
| Target selection | Categories, rules, exemptions, ordered exceptions and legacy list conversion | Entity input, custom kinds, direction semantics and storage version |
| Settings | Typed schema, strict revision checks and independent field updates | Payload bounds, actor checks, copy strategy, persistence and acknowledgements |
| Energy | Bounded storage, proportional plans and fair transfer scheduling | Receiver order, actual transfers, transaction scope and cursor retention |
| Client | Fitted controls, item drop integration, playback and field effects | Screen content, optional help address, asset selection, shader registration and profile storage |

## Build

The Gradle wrapper uses a Java 21 toolchain for the root build and emits Java 17 library bytecode. A Java 17 toolchain is needed for the 1.20.1 adapters.

```sh
./gradlew :check
./gradlew build --console=plain --max-workers=2
```

The first command runs the Java contracts. The second builds loader artifacts in the respective module's `build/libs/`. Before Fabric consumer remapping, the matching Core adapter must be built. [Operations](Operations.md) covers the explicit tasks and loader versions. [Validation](Validation.md) distinguishes the Java checks from game loading, native screen behavior and persistence after reload.

The source and artwork remain subject to the repository license. Each adapter packages the license under `META-INF`.
