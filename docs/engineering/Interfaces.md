# ZeroMods Core 0.1.6 | Domain interfaces and storage

[Documentation index](index.md) · [Client integration](Client.md) · [Consumer code](History.md)

## Network ownership and availability

`ManagedNetwork<N>` stores UUID, namespaced kind, owner, name, history, current membership and extension data. The name limit is 128 Java characters. Property values are limited to 4096, with namespaced keys. The first added node establishes the anchor. Removing that node leaves its historical anchor intact. Member and node views are read-only but live. Snapshot collections are copies. Addresses used as keys need stable equality (`ManagedNetwork.java:7-22,24-43,49-67`). A per-dimension store uses `BlockPos`. A cross-dimension directory can use `NodeAddress` with a nonblank dimension and three coordinates (`NodeAddress.java:3-5`).

| Actor | Configure | Use | Discover |
|---|---|---|---|
| Missing | No | No | No |
| Owner or member | Yes | Yes | Yes |
| Other authenticated actor | No | Public use | Public use or discoverable |

`ManagedNetwork.java:44-48` and `NetworkAccess.java:3-9` implement the same tests. The latter copies the membership set. Mutating methods do not accept an actor. The host authorizes mutations on the server thread, checking sender, held item, range, loaded world target and payload limits. Client snapshots should contain only fields needed by that view (`README.md:42-49` at `ce0d36d` and `docs/extension-guide.md:9-13,33-45`).

`NetworkDirectory.java:12-28` keys membership by UUID, tracks loaded positions separately and clears availability on successful restore. Duplicate IDs fail before replacing the live directory. A compatible merge moves the absorbed nodes without adding the absorbed permissions. Explicit split accepts a nonempty proper loaded subset and a new ID. The branch inherits members, access and properties (`NetworkDirectory.java:29-45`).

`NodeIdentities.java:28-82` first indexes stored positions, preferring the loaded original when IDs are copied. The host store supplies position-to-UUID maps. Position reuse removes stale entries. Same-owner moves remove every old position before adding destinations, allowing swaps. Empty networks are dropped. Issuing and persisting fresh identities, legacy replacement policy and dirty marking depend on the host.

`PhysicalNetworkReconciler.java:17-49,55-102` consumes ordered, disjoint, observed components. An observed missing or owner-changed position leaves its prior membership. Unobserved prior positions can still bridge otherwise disconnected fragments. Candidates rank by anchor at the first node, another component anchor, then UUID. A partial network already assigned in this refresh can override the first unassigned candidate. A new branch copies policy from its prior match. Host traversal remains separate (`ConnectionPolicy.java:5-12`, `NetworkTraversal.java:7-18`).

## Save format

The loader-specific `NetworkSavedData.java:8-47` codecs use one store per server level and host-selected name matching `[a-z0-9_]+`. 1.20.1 supplies separate load and creation callbacks. 1.21.1 uses registry-aware methods, with a third null factory argument on Fabric and Forge and two arguments on NeoForge. The payload is consistent across all five.

| NBT field | Representation |
|---|---|
| Schema, Networks | Integer 1 and list of compounds |
| Id, Kind, Name | UUID, namespaced string and display string |
| Owner, Anchor | Optional UUID and optional packed long |
| Nodes | Sorted packed long array |
| Members | List of compounds containing Id, sorted by UUID |
| PublicUse, Discoverable | Boolean values |
| Properties | Compound mapping namespaced keys to strings |

Unknown schema and missing network ID throw. The codec does not explicitly require every field to be present. A well-formed schema number alone cannot establish completeness. No loaded flags, host identity map, cross-world dimension or settings transport live in this record. Save scheduling belongs to the host.

## Filtering

`EntityCategories.java:4-18` defines hostile 1, passive 2, player 4, dropped item 8, nonliving 16 and projectile 32. The legacy mask only spans 31. A legacy nonliving selection also receives bit 32 during conversion. A host version marker prevents repeating conversion. The subject adapter resolves actual entity and dropped-item registry IDs or #tags (`MinecraftEntitySubject.java:14-36`).

`TargetExceptions.matches` rejects null, spectators and an exempt owner before exclusions, inclusions and the normal selection. The selection combines category, age, UUID, scoreboard tag, entity type and item type before inversion (`TargetExceptions.java:47-71`, `EntitySelection.java:17-30`). `includes` alone ignores exclusion precedence. `add` moves an existing kind and ID between ordered sets even after a renamed display label. Direct set mutation bypasses that invariant (`FilterTarget.java:19-28`, `TargetExceptions.java:14-40`). `FilterRegistry` and `FilterRule` allow new namespaced predicates independent of this fixed bit mask.

`FilterTargetTags.java:14-42` encodes Kind, Id and Name. Kind must occupy 1 to 32 characters. The host supplies the ID and name bound and acceptance predicate. Only the first maxEntries slots are examined. Invalid entries in that prefix can reduce the final count. `LegacyLists.java:26-51` checks capacity by list mode before folding old modes into bits and exceptions. The host accounts separately for pre-existing destinations. `LegacyListUpdates.java:28-55` compares before, applied and current snapshots to preserve changed entries when undoing an earlier list update.

`DirectionalRules.java:4-10` keeps references. A mutable custom rule needs a separate host copy. Removing an override restores current fallback behavior. `DirectionFrame.java:5-11` defaults invalid ordinals to WORLD. `CrossingSense.java:5-11` masks relative inward and outward bits.

## Settings and energy

`Setting.java:5-15` validates namespaced key, runtime type, default and predicate. `SettingsSession.java:22-53` checks actor then whole revision. Invalid values fail without a write. A repeated value is unchanged. Returning to default removes the override. A reset clears all overrides under the same authority. Applied changes advance revision and invalidate the cached snapshot. Append-only schema growth refreshes the snapshot without advancing revision. The snapshot copies its map. Mutable values still require deep copying or an immutable representation.

`SettingsEdits.java:22-45` takes a bounded list of independent changes and a schema. A repeated, unknown or invalid property fails before writers run. Already-applied values are ignored. A different current value than the supplied before value records conflict. Atomic conflict writes nothing. Non-atomic mode retains nonconflicting changes. The host supplies a sufficiently deep copy, validates authority, and owns transport, persistence and acknowledgements.

`EnergyBuffer.java:9-25` clamps transfers to capacity, stored energy and per-call limits. Simulation and restoration avoid the dirty callback. `ProportionalEnergyAllocator.java:15-109` creates a capacity-bounded plan, treats negative capacities as zero and resolves largest-remainder ties by earlier index. Large products use exact arithmetic. `FairEnergyDistributor.java:12-74` delivers instead, with a copied limits array or a shared integer budget. A sender must return actual acceptance. Rejected small portions get one pooled retry in cursor order. The equal mode rotates after even division and retains its original cursor on complete refusal. The host debits only transferred units, saves the next cursor and supplies loader-specific transaction handling. A throwing sender has no general rollback in this class.
