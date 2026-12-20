# Extending ZeroMods Core

## Network definitions

Create a `ManagedNetwork<NodeAddress>` (or `BlockPos` in a dimension-scoped adapter) with a persisted UUID and namespaced kind such as `examplemod:storage`. Register it in a per-world `NetworkDirectory`.

A virtual network supplies explicitly assigned members. A physical network supplies observed components to `PhysicalNetworkReconciler`. Both use the same identity, ownership, nodes and settings model. Link geometry, resource budgets and transfer decisions belong to a connection/service policy; do not subclass the network into competing data models.

Snapshot/restore round trips must preserve IDs, names, members and historical anchors. Availability is always reconstructed from loaded chunks. Never call a chunk-loading getter while finding available nodes. Restore unknown save schemas with an explicit migration or error, not a silently empty network.

`ManagedNetwork.property` supports namespaced, bounded strings for mod-specific persisted metadata. Keep secrets out of client-visible snapshots. The host is responsible for permission checks and synchronization; do not send a full server snapshot merely because a GUI is open.

Pass each observed address at most once to `PhysicalNetworkReconciler`. A missing chunk does not prove that its connections were removed. Include a missing block in the observed set only after checking its loaded position. An explicit `NetworkDirectory.split` accepts only loaded nodes. Preserve the order of components and the first node in each component to keep the chosen network identity stable.

## Persistent node identities

Use `NodeIdentities.reconcile` before physical topology reconciliation when node addresses can
be reused or moved. Supply `Node` adapters for loaded hosts and a `Store` for the host's existing
identity codec. Identity assignment must mark the host dirty. `replacement()` is the host's
explicit policy for newly placed nodes at legacy addresses with no recorded identity.

Core handles address reuse, same-owner relocation and copied identities. It preserves unloaded
members and never assigns duplicate loaded identities to the same original node. Hosts retain
save keys, migration rules, settings inheritance and world access. A store must return valid
identity maps; Core takes a mutable copy and sends the updated map back through `write`.

## Settings and GUI

Register a `Setting<T>` with a namespaced ID, immutable value type, valid default, validator, translation label and tooltip. Build controls from the same definitions used to validate updates. `SettingsSession` rejects unauthorized, stale, unknown and invalid writes. It returns `UNCHANGED` for no-op updates, preventing unnecessary save/sync traffic.

A settings value must be immutable (for example, a scalar or immutable record). The snapshot copies the map, not arbitrary value objects. Supply a host-specific disk/wire codec for custom values; never deserialize arbitrary classes from a packet.

For independent concurrent edits, use `SettingsEdits` with a finite property schema and
before/after values. Core applies changes to a copied snapshot, merges unrelated properties,
rejects unknown or duplicate keys, and rolls back an atomic batch on conflict. Properties own
value validation and copying. The host owns payload decoding/limits, scope and permission checks,
side effects, acknowledgements and persistence. FE's NBT schema is deliberately not part of Core.

`SettingsSession` remains the strict whole-revision API for simple editors; using it deliberately
rejects stale revisions rather than rebasing independent properties. These are distinct policies,
not interchangeable wire protocols.

Use `SettingsSession.reset(actor, expectedRevision)` for a whole-session reset. It checks permissions and the revision, then clears overrides in one operation. A repeated reset returns `UNCHANGED`. A property editor can instead send the defaults for just its own keys as one atomic edit. An immutable snapshot can be reused until a setting or the schema changes.

The server is authoritative. Send the expected revision with an edit, apply it on the server thread, and return the new snapshot or a clear rejection. Preserve text focus while receiving acknowledgements. Flush valid debounced text edits when leaving the screen.

Use `CanvasFit`/`FittedScreen` for one coordinate transform across rendering, hover, clicks, releases and drags. Use its `drawLabel` and `drawParagraph` helpers for bounded text with full-text hover disclosure; pass mouse coordinates in the fitted canvas when rendering. Create a `UiTheme` per visual style; do not mutate a global palette. Current consumer screen layouts are retained during extraction; new screens should compose Core components and keep domain-specific navigation in the mod.

## Filters

`FilterRegistry<T>` lets a mod register additional categories using namespaced IDs, labels, help and predicates. `FilterRule<T>` combines category matches with OR, constraints with AND, then applies inversion. Eligibility/exemptions remain outside inversion.

`EntitySelection` is the common Minecraft entity-filter contract. `MinecraftEntitySubject` handles real registry IDs, registry tags, UUIDs, scoreboard labels, living age and the standard categories in `EntityCategories`: hostile, passive, player, dropped item, projectile and other nonliving entities. Each entity reports exactly one. Mod-specific categories belong in the registry rather than enlarging this bit mask.

Selections saved before the projectile bit existed counted projectiles as nonliving. Read them with `EntityCategories.fromLegacy` and store a version marker with new saves, so old rules keep matching the same entities.

`TargetExceptions` adds named exceptions to a category selection. An excluded target never matches, an included target always matches, and everything else follows the selection; spectators and an exempt owner match neither list. `FilterTarget` defines the standard kinds (entity type or tag, item or tag, player, individual entity). A mod adds its own kinds by using its own kind strings and wrapping `TargetMatcher.STANDARD`. `FilterTargetTags` stores targets as `{Kind, Id, Name}` NBT.

`LegacyLists` rewrites the older list modes (listed only, all but listed) and an inverted selection as categories plus exceptions with the same results. Check `fits` before folding so no entry is dropped.

Use separate `DirectionalRules` instances for separate purposes (blocking vs sensing). The direction key must describe movement consistently on both endpoints. Missing keys inherit the common rule; don't automatically convert missing keys into empty filters.

## Animated tutorials

Implement `TutorialScene<GuiGraphics, Component>` with a stable scene ID, title, finite duration, caption, full caption list for layout, and render method. Group scenes in `TutorialLesson` with a namespaced lesson ID and content revision.

Use `seekAndPause(seconds)` for scrubbing. The next playback frame establishes a fresh clock, so paused time never advances the lesson. Compute the active chapter page after updating the clock and draw the caption for the same scene.

Open `TutorialScreen` explicitly from a help button, supplying the parent screen, title, help text, theme and initial chapter. For an optional external help button, pass a `GuideLink` with a short label and an HTTPS address as the last constructor argument. Minecraft asks before opening the link. Canceling returns to the same chapter and playback state. Opening the link leaves the lesson paused. Core supplies chapter paging, pause/play, replay, previous/next, keyboard navigation and seeking. Scene content keeps a 480×180 design canvas; the player scales it to its viewport.

Use `TutorialTimeline` for deterministic interpolation and `ModelPreview.item` for block/item assets. Supply every caption variant through `captions()` so longer captions do not collide with playback controls. Very long prose should be divided into steps.

`TutorialProgress` is per profile and persisted explicitly by its host. It has no automatic-open hook. Bump the lesson revision when completion needs distinguishing from older content; do not force a popup when a revision changes. Core does not play narration or alter the player's global narrator preference.

## Visual effects

Use `HexFieldPattern` with world-space coordinates, a shared impact origin and shared impact timestamp across adjacent sections. Every section must use the same style and clock for a seamless wave. Texture/model assets and color presets belong to the mod.

`EnergyRenderTypes.translucent` supplies depth-tested, fullbright translucent rendering. Create/cache the RenderType once per texture/style, not once per frame. It writes color but not depth, so it should be used for appropriate translucent energy surfaces rather than opaque hardware.

`ModelPreview` balances pose pushes/pops even if rendering throws. Custom renderers should do the same. Client types remain under the Minecraft client's adapter packages and must not be referenced from common/server initializers.

## Energy

Use `EnergyBuffer` when implementing a loader adapter. Simulate calls never mutate storage or invoke the dirty callback. Persistence restoration clamps to capacity without triggering a write callback. Host FE or Fabric transaction adapters must honor their own loader's commit/rollback semantics.

`ProportionalEnergyAllocator.allocate` splits energy in proportion to capacity and breaks ties by index. It returns a plan without moving energy.

Use `FairEnergyDistributor.distribute` when each recipient has a separate limit. Use `distributeEqually` for one shared integer budget with no individual limits. Pass a callback that returns how much each authorized recipient actually accepted. Subtract only that amount from the source and retain the returned cursor for the next cycle. Both methods retry pooled remainders for recipients that require whole native units. Keep extraction and delivery on the server thread.
