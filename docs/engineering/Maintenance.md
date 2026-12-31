# ZeroMods Core 0.1.6 maintenance

[Documentation](index.md) · [Integration examples](Integration.md) · [Client](Client.md) · [Build matrix](Operations.md) · [Contracts](Validation.md)

## Compatibility boundaries

| Proposed change | Related code | Regression signal |
| --- | --- | --- |
| New saved field or node property | `ManagedNetwork`, `NetworkSavedData` on all five targets, host migration | Schema 1 data reopens with historical anchor, unchanged policy and zero initial availability |
| New identity or ownership rule | `NodeIdentities`, `PhysicalNetworkReconciler`, `NetworkDirectory`, host identity map | Original alongside a copy, two moved nodes swapping addresses, hidden bridge and changed owner |
| New entity or item rule | `EntitySelection`, `TargetMatcher`, `FilterTargetTags`, loader subject adapters, client label and icon fallback | Exemption, exclusion precedence, invalid registry ID, legacy conversion and unknown target kinds |
| Mutable directional rule | `DirectionalRules`, `DirectionFrame`, `CrossingSense` | Removing a custom rule exposes the current shared default. Independent rules retain their own state after shared edits. |
| New editor field | `Setting`, `SettingsSchema`, `SettingsSession` or `SettingsEdits`, host packet codec | Wrong types fail, a revoked user cannot write, two editors do not overwrite unrelated changes |
| New storage or recipient adapter | `EnergyBuffer`, `FairEnergyDistributor`, `ProportionalEnergyAllocator` | Simulation leaves storage alone. Refusal and native minimum increments conserve stored plus delivered units. |
| New tutorial behavior | Java clock and progress, Minecraft helper, five `TutorialScreen` copies and seek bars | Timeline focus, stale frame time, chapter page change, long captions, cancellation and replay |
| New visual preset | `SphereFormation`, `PlanarProjection`, `EnergySurface`, shader resources and host vertices | Stable preset IDs, consistent coordinates, shared edge alpha and explicit visual comparison across render paths |
| Game version or loader change | Loader build and manifest, game API signatures, browser registration, shader and resource discovery | A dedicated server starts without client class loading. Consumer metadata selects the matching artifact. |

## Network recovery

**Membership disagreement.** A network UUID identifies a network. A node UUID identifies one physical instance. An address is reusable. A historical anchor can remain at a removed address. An apparent ownership conflict at that address needs comparison of the active member set, owner, node identity store and current observation set.

**Missing bridge.** A valid component must be nonempty, disjoint and fully included in the observed set. Components describe the existing groups. The observed set also records confirmed empty positions. An unloaded gap must remain outside observation. A live host can distinguish a false split from a genuine removal by reproducing the same component list with and without an observed gap, as in page 08 of the [drawing](Architecture.drawio).

**Read-only views.** `memberIds()` and `nodes()` remain live. Adding or removing through their iterators can raise `UnsupportedOperationException`. The owning model provides `addMember`, `removeMember`, `addNode` and `removeNode`. A traversal that needs removals can collect them before invoking those mutators. The host remains responsible for reverse indexes, dirty flags and notifying clients.

**Restore failure.** The root directory constructs and validates a replacement before changing its live map. The loader codec builds a fresh store. An unsupported schema, missing network identity or duplicate UUID is a reason to keep the original level data intact and diagnose the decoder. Forced empty initialization can discard recoverable topology. A consistent recovery also requires the host's node identity map and block records. Availability is transient and must be reconstructed after load.

## Selection and migration

The movement key and rule source resolve before entity selection. A missing override inherits the current shared rule. Setting an override stores a reference. Independent mutation requires a host-owned copy. A relative frame maps inward to bit 1 and outward to bit 2. Sanitization masks to those two bits. Invalid frame ordinals fall back to world directions.

A legacy nonliving mask of 16 becomes 48 to retain projectile matching. A modern projectile-only mask of 32 passed through the legacy conversion becomes zero. A persisted schema marker therefore determines when conversion is valid. Inverted old masks are folded within the six current category bits. Mode 1 clears the affected group and adds explicit inclusions. Mode 2 sets the group and adds exclusions. The conversion's size test counts the two destination modes separately and does not inspect existing exceptions.

For an undo, `LegacyListUpdates.restore` compares before, applied and current entry records. A later manual move, rename or removal takes priority. The category result uses `(current & ~changed) | (before & changed)` with `changed = before ^ applied`. It preserves changes to untouched categories. It cannot distinguish a newer edit to a bit also changed by the original update. A versioned update must retain the before and applied snapshots if it needs this inverse operation.

## Client diagnosis

| Symptom | Check first | Related boundary |
| --- | --- | --- |
| Absent browser targets | Host registered the actual `StackDropScreen` class before plugin discovery, browser enabled and positive dimensions | JEI takes a class snapshot. EMI uses generic handlers only where present. Forge 1.21.1 declares JEI alone. |
| Drag highlights one place but accepts another | Ingredient has multiple valid stack variants | EMI draws targets for the first variant with targets. The drop search accepts the first actual hit across variants. |
| Drop target extends into neighboring control | Screen and canvas units, near and far rounding | Inner hit bounds use ceil then floor. The drawing scissor uses floor then ceil. |
| Tooltip for a fourth entry below three visible rows | Page zero with ≥4 entries and a vertical offset of 78 through 82 | The panel height is 83. Integer row calculation at 78 gives index 3 even though only 0 through 2 render. |
| Tutorial jumps during resume | Clock reset after seek, scene change or pause | The first subsequent frame establishes a new origin. Direct `advance` bypasses pause handling and the 250 ms cap. |
| Missing help action | Core minimum and selected artifact | A host relying on the seventh argument requires 0.1.6. The older constructor intentionally supplies a null link. |
| Broken field seam | Section coordinates, source frame, timestamps and per-vertex progress | The plane and the sphere have separate coverage formulas. Matching shader and CPU pixels are not guaranteed. |
| Shader pack not used | Active pipeline, override capability, shadow pass and eyes shader result | The optional bridge returns the supplied fallback. A reflective runtime failure disables the bridge. |

## Build and release diagnosis

A compiler error referring to `GuideLink` points first to source selection. A runtime missing-method error points to the loaded artifact and nested dependency resolution. A missing Fabric remap input points to the matching adapter build. The adapter's metadata, class contents and embedded version identify different failure points.

The release unit is a particular game and loader target. Comparison across consumers only makes sense within that target and release batch. [Operations](Operations.md) describes the shared artifact policy. [Validation](Validation.md) distinguishes Java contract coverage from native loader, rendering, installation and world checks.
