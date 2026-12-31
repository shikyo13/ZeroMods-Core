# ZeroMods Core 0.1.6 | Verification and known limits

[Documentation index](index.md) · [Release checks](Operations.md)

## Existing root contracts

The root check task includes eight JavaExec entry points (`build.gradle:8-36`). Each Java program has a separate main method. The contracts below target domain logic. Loader registration, real game input and saved-world integration require separate checks.

| Contract | Coverage |
|---|---|
| LegacyListUpdatesTest 11-42 | Reset, replacement, unrelated item and category, manual additions and removals |
| EnergyDistributionTest 6-68 | Capacity ties, wide arithmetic, cursor rotation, pooled retry and refusal |
| NetworkLifecycleTest 19-64,76-93 | Invalid restore, hidden bridge, split and merge policy, owner change, traversal, copy, movement and swap |
| SelectionTest 9-48 | Owner and spectator exclusion, age, inversion, short circuit, self-copy, exception precedence and direction fallback |
| SettingsTest 17-59 | Types and authority, stale revision, reset, definition growth, no writer on invalid or atomic conflict |
| PlaybackTest 7-41 | Reversed time, frame cap, pagination, paused seeks, replay and invalid restore |
| CanvasFitTest 4-15 | Six viewport widths, inner bounds and inverse pointer transform |
| ImpactTest 6-27 | Wave copying, expiry, ring counts, preset mapping and endpoint coverage |

Earlier external fixtures covered additional properties. `CoreContractTest.java:53-56,67-73,81-88` covers simulated storage, randomized capacity bounds and finite surface geometry. `PlanarProjectionTest.java:16-58` checks intermediate monotonicity, adjacent patch seams and bounded guides. `ProjectionContractTest.java:8-40,49-92` checks sphere continuity, fallback IDs, glow and clipped contours. They are absent from the current eight named mains. Recovery would require adapting the old assertion helper and checking historical geometry bounds.

`docs/validation.md:15-47` describes September NeoForge game tests and a development client profile, including a full Flux build failure during sound verification. These are historical reported results. They establish neither current adapter compatibility nor a continuing sound failure.

## Open checks

| Priority | Source observation | Acceptance evidence still needed |
|---|---|---|
| First | The seventh guide argument requires 0.1.6. The upstream 0.1.5 baseline lacks the overload. | Matching revision pairs and nested artifact hashes by target, then joint loading, energy transfer and save reload. |
| First | Five level codecs repeat payload logic with three creation signatures (`NetworkSavedData.java:12-47`). | Per-target schema 1 round trips with removed anchor, unknown schema, missing identity, duplicate networks and partial chunk observation. |
| First | `SettingsEdits.java:22-45` relies on the caller for deep copying and permissions. | Two editors changing separate and overlapping fields, authorization changes and real acknowledgement behavior. |
| Next | Forge 1.21.1 JEI yields to EMI at `CoreJeiPlugin.java:24-29` but `build.gradle:19-26` declares only JEI and that tree lacks the EMI plugin. Fabric builds pin EMI without manifest bounds. | Supported browser combinations including neither, optional plugin absence and version mismatches. Availability of EMI on Forge 1.21.1 was not established. |
| Next | `EmiOverlay.java:16-23` lacks finally around its pushed pose. `ExceptionListPanel.java:78-83,113-135` accepts bottom padding for tooltips, permitting index three beyond the three drawn rows. | Controlled overlay error, scaled target edges, bottom padding on a list of four entries and multi-stack highlights. |
| Next | New support navigation and current shader integration lack direct game checks in the root tasks. | Confirm and cancel from playing and paused states, long captions and unavailable shader bridge. |

## Earlier comparison harness

The historical baseline contains 44 Java sources matching v0.1.4. `Measurements/Sample.java:9-44` measures allocation and time using JVM management counters, with six warmups and seven measured rounds. Cases cover topology, predicates, snapshots and geometry. `SelectionBench.java:15-34` uses 4096 seeded synthetic subjects. `repeat.sh:4-15` alternates launch order across three pairs and combines matching CSV files. Existing stale matching files could contaminate the totals. `selection.py:6-10` and `summarize.py:6-10` both compare baseline to itself without an argument, and use checksum equality before median comparison with an argument. These historical scripts supply no current latency or allocation result.
