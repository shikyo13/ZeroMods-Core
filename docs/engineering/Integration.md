# ZeroMods Core 0.1.6 integration

[Documentation](index.md) · [Interfaces](Interfaces.md) · [Client](Client.md) · [Maintenance](Maintenance.md) · [Architecture](Architecture.drawio)

## Source ownership

The common Java packages are under `src/main/java/com/zeromods/core/`. Code with shared Minecraft imports belongs under `minecraft-common/src/main/java/com/zeromods/core/`. The loader modules each add `src/main/java/com/zeromods/core/` below the module root. Entry points and the two world adapters use a loader-specific subpackage. Client classes stay out of common server initialization.

| Package or adapter | Host call | Boundary |
| --- | --- | --- |
| `network` | `NodeIdentities.reconcile` before `PhysicalNetworkReconciler.reconcile` | Run on the server thread. Supply loaded nodes, ordered disjoint components and the actual observed positions. |
| `filter` | `TargetExceptions.matches` with `TargetMatcher.STANDARD` or an extension | The host supplies the current owner and entity, stable direction keys and filter version. |
| `settings` and `sync` | `SettingsSession.apply` or `SettingsEdits.apply` | The caller chooses a concurrency policy, resolves a loaded target and enforces transport and authority. |
| `energy` | `EnergyBuffer`, `ProportionalEnergyAllocator` and `FairEnergyDistributor` | Planning has no side effects. Distribution invokes the host's real transfer callback. |
| `ui` and `client` | `CanvasFit`, `FittedScreen`, `StackDropScreen` | Browser rectangles use screen coordinates. Host controls use canvas coordinates. |
| `tutorial` | `TutorialLesson` and `TutorialPlaybackController` | The owning mod supplies scene contents, opens the screen and persists profile progress. |
| `animation` and `client` | `EnergySurface`, `PlanarProjection`, `EnergyRenderTypes` | The renderer supplies common world coordinates, progress, time, shader registration and draw callbacks. |

The examples use JShell syntax with the compiled Java library on the classpath. The topology example uses integer addresses. The corresponding production host uses an address type whose equality remains stable when used as a key.

## Physical network refresh

```java
import com.zeromods.core.network.NetworkDirectory;
import com.zeromods.core.network.PhysicalNetworkReconciler;
import com.zeromods.core.network.PhysicalNetworkReconciler.Component;
import java.util.List;
import java.util.Set;
import java.util.UUID;

var owner = UUID.randomUUID();
var directory = new NetworkDirectory<Integer>();
var topology = new PhysicalNetworkReconciler<Integer>(directory, "example:field");
var all = Set.of(1, 2, 3);
var first = topology.reconcile(
    List.of(new Component<>(owner, "Field", List.of(1, 2, 3))), all);
var endpoints = List.of(
    new Component<>(owner, "Field", List.of(1)),
    new Component<>(owner, "Field", List.of(3)));

var hidden = topology.reconcile(endpoints, Set.of(1, 3));
var split = topology.reconcile(endpoints, all);
```

Both endpoints have the same UUID in `hidden`. Position 2 was outside observation, so its saved membership remains available to explain an unseen connection. The directory's loaded set excludes 2. In `split` the observed set includes 2, but no component contains it. The reconciler removes the missing position. The first endpoint retains its UUID. Position 3 acquires a new one with the same policy. This sequence follows `NetworkLifecycleTest.java:19-49`.

Three inputs prevent accidental data loss in a real refresh.

1. **Identity.** The host stores an address-to-UUID map for each network. The identity pass sorts known originals ahead of copies, assigns a fresh ID to a duplicate and collects same-owner moves. Removing all origins before adding destinations permits swaps. Host setters and store writes must persist the result.
2. **Observation.** An address is observed when the host knows its current state, including confirmed absence. Supplying a large region as fully observed when chunks are missing can convert uncertainty into removal. Supplying only surviving blocks can prevent removal of confirmed gaps.
3. **Order.** Breadth-first traversal follows the supplied neighbour order and visits each key once. Physical component order affects assignment. The anchor at a component's first node ranks ahead of other matching anchors. A previously assigned partial network can override the first unused candidate. For a stable outcome, the host chooses a stable traversal and component order.

An explicitly assigned network can omit physical discovery. Its connection policy can instead use `ConnectionPolicy.explicitMembers`, which copies the input set. A policy constructed before a membership change retains the earlier copy.

## Settings transactions

A host authorizes the sender, current held tool, dimension, range, target and operation before committing a change. It owns packet bounds, scheduling, feedback and save calls. A network member's grant alone cannot establish whether the intended target is still loaded.

```java
import com.zeromods.core.settings.Setting;
import com.zeromods.core.settings.SettingsSchema;
import com.zeromods.core.sync.SettingsSession;
import java.util.HashSet;
import java.util.UUID;

var allowed = new HashSet<UUID>();
var actor = UUID.randomUUID();
allowed.add(actor);
var schema = new SettingsSchema();
schema.register(new Setting<>("example:limit", Integer.class, 0,
    "example.limit", "example.limit.help", value -> value >= 0 && value < 10));
var session = new SettingsSession<UUID>(schema, allowed::contains);
long revision = session.snapshot().revision();
var applied = session.apply(actor, revision, "example:limit", 5);
var stale = session.apply(actor, revision, "example:limit", 4);
allowed.clear();
var denied = session.reset(actor, session.snapshot().revision());
```

The first request returns `APPLIED` at revision 1. The second returns `STALE` although 4 is a valid value. The reset returns `DENIED` because permission has been revoked. Authorization is evaluated afresh before revision comparison. Repeating a current value returns `UNCHANGED`. Returning to the default removes its override. Adding a definition refreshes a cached snapshot without incrementing the session revision.

For a field editor that must merge independent changes, `SettingsEdits.apply` takes a different approach. Each change describes its original and requested value. For a live pair `[1, 4]` and changes `1 → 2` and `2 → 3`, the first field still agrees and the second conflicts. Atomic mode returns a separate unchanged copy with the conflict flag set. Independent mode returns `[2, 4]` with the same flag. A value already equal to its requested result needs no write. A malformed third change fails validation before any writer executes, even when an earlier conflict was found.

A copy function must isolate every mutable property reachable by a writer. Side effects in a writer or an alias to the original cannot be undone by discarding the result. See `SettingsTest.java:17-59` and architecture pages 13, 14 and 29.

## Energy transactions

```java
import com.zeromods.core.energy.FairEnergyDistributor;
import com.zeromods.core.energy.ProportionalEnergyAllocator;

int[] plan = ProportionalEnergyAllocator.allocate(5, new int[]{1, 3, 4});
int[] remainingRoom = {0, 4, 5, 3};
var result = FairEnergyDistributor.distribute(9, remainingRoom, 1,
    (index, offer) -> index == 1 ? 0 : index == 2 ? offer : Math.min(1, offer));
```

The independent plan is `[1, 2, 2]`. Its quotients are `[0, 1, 2]` and the two spare units go to the largest remainders, 7 and 5 out of 8. Planning neither drains a source nor calls a receiver.

The callback above models receiver responses from `EnergyDistributionTest.java:34-40`. Index 0 has no room. The three active recipients receive offers of 3 and report 0, 3 and 1. The second pass sends 2 more to index 2. A retry from the original cursor gets one more accepted unit at index 3. The result is **7 transferred, 2 remaining, next index 0**. The input limits remain unchanged.

Real callbacks must transfer only the offered and authorized amount, return the amount actually committed and charge the corresponding source exactly once. The distributor can call the same receiver more than once. Clamping a callback's return value cannot undo an excessive transfer or recover from a throwing receiver. The loader adapter must coordinate simulation, commit and any rollback.

| Input | Scheduling implication |
| --- | --- |
| Limited supply and independent ceilings | `distribute` accepts a long total and clones the integer ceilings. A positive-supply even split without remainders or retries retains the normalized start. |
| Shared integer budget | `distributeEqually` rotates after an even accepted split. A complete refusal returns the original cursor, including a negative cursor. |
| Receiver accepts only whole native units | An initial small share can fail. A final pass offers the remaining pool in cursor order, limited by remaining room where applicable. |
| Simulated storage | `EnergyBuffer` reports a bounded transfer without side effects. `restore` clamps saved energy silently. A positive committed change calls the listener after mutation. |

## Client entry points

Register screen classes implementing `StackDropScreen` during client setup before browser discovery. The screen supplies a panel exclusion and stack-specific rectangles in screen coordinates. The browser supplies an item copy, leaving inventory ownership with the host. [Client integration](Client.md) traces the two plugin dispatch paths.

The tutorial constructor without support accepts the parent, title, help, lesson, theme and starting chapter. The 0.1.6 overload accepts a seventh `GuideLink`. Dynamic scenes supply every caption variant for layout. A host may record completion explicitly with `TutorialProgress.complete` and persist a profile snapshot. Merely leaving the screen does not establish completion.
