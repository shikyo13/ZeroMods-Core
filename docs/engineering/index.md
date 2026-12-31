# ZeroMods Core 0.1.6 documentation

> **Development reference** `ce0d36dc78`. [Branch differences](../../README.md#source-versions).

[Overview](Project-overview.md) · [Editable architecture](Architecture.drawio)

## Guides

| Subject | Material |
| --- | --- |
| [Integration](Integration.md) | Host responsibilities and Java examples for a physical network, a settings transaction and energy delivery |
| [Domain interfaces](Interfaces.md) | Authority, transient availability, level storage, filtering, settings and energy contracts |
| [Client integration](Client.md) | Coordinate transforms, ghost drops, lesson controls, projection and shader data |
| [Build and release](Operations.md) | Loader versions, compile-only integrations, build commands, canonical artifacts and recovery |
| [Maintenance](Maintenance.md) | Change impact, diagnosis, world recovery, migration and options for stale state |
| [Validation](Validation.md) | Java contract coverage, integration boundaries and historical comparison limitations |
| [Compatibility](History.md) | Version history, 0.1.5 to 0.1.6 migration and recorded consumer dependency ranges |

The Java library under `src/main/java/com/zeromods/core/` builds independently of Minecraft. Shared game code lives in `minecraft-common/src/main/java/com/zeromods/core/`. Every loader module adds its matching adapter tree. The source baseline is `ce0d36d`. Its direct parent `ba8da65` provides the older six-argument lesson constructor.

## Architecture pages

Page 01 links to every detailed view. Each detail page returns to the overview and offers related views. Source labels identify the corresponding class or build file. Hover text adds branch conditions, data formats and host responsibilities. Navigation, flow, component and constraint layers can be edited separately.

The diagram uses blue for inputs and components, green for active or successful paths, violet for associated or retained state, amber for checks and red for refusals and risks. Outcome labels remain explicit without color. Page 28 records the scope of older external comparisons. Those fixtures are separate from the repository's Java checks.

| Page | View | Engineering question |
| --- | --- | --- |
| 02 | Library and adapters | Which code is compiled into an installable adapter? |
| 03 | Host and library calls | Where does a host-authorized change cross into Core? |
| 04 | Network access | Who can discover, use or configure a network? |
| 05 | Directory lifecycle | Which fields survive unloading, splitting, merging and restoration? |
| 06 | Node identities | How do copies and swaps retain the right identities? |
| 07 | Physical reconciliation | How are observed components assigned to existing networks? |
| 08 | Hidden bridge and split | How can identical endpoints produce two different networks? |
| 09 | Level storage | Which fields are serialized in a level record? |
| 10 | Entity eligibility | What determines a target match? |
| 11 | Legacy filter migration | How are earlier list modes and masks converted? |
| 12 | Manual edits and rules | Which later edits survive undo and how does direction affect selection? |
| 13 | Strict settings session | When does an edit or reset advance the revision? |
| 14 | Property edit batches | Which fields can change on a conflict? |
| 15 | Storage and allocation | What separates a transfer from a proportional plan? |
| 16 | Fair delivery | How are limits, refusals and native increments handled? |
| 17 | Delivery examples | How do actual units move across successive passes? |
| 18 | Fitted coordinates | How are rendering and input coordinates related? |
| 19 | Recipe browser selection | When do JEI or EMI serve a stack drop? |
| 20 | Exception editor | How does an entry reach the appropriate visual column? |
| 21 | Lesson clock | Which chapter and caption follow a delayed frame? |
| 22 | Help link and progress | How does optional navigation interact with replay and saved completion? |
| 23 | Field geometry | What makes adjacent sections share a consistent reveal? |
| 24 | Shader selection | Which path registers a shader or uses the vanilla fallback? |
| 25 | Loader selection | Which Java and loader versions apply? |
| 26 | Build and bundle verification | How can two nested artifacts be checked against one reference? |
| 27 | Contract coverage | Which behavior can run without Minecraft? |
| 28 | Historical comparisons | What can the external comparisons establish? |
| 29 | Concurrent editors | What happens when two editors change the same field? |

## Reference conventions

The adapter prefixes in build and client tables identify Fabric 1.20.1 (F20), Fabric 1.21.1 (F21), Forge 1.20.1 (G20), Forge 1.21.1 (G21) and NeoForge 1.21.1 (N). The scope of a repeated source filename follows its game and loader label. Revision-prefixed source references identify a file at that Git revision. Unprefixed shared Java classes use `ce0d36d`. Common runtime assets are under `src/main/resources/assets/zeromodscore/`.
