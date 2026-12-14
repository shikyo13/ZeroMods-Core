package com.zeromods.core.network;
import java.util.*;
/** Adapts physical components into the same model used by explicitly assigned networks.
 * Split is deferred while any previous node is unobserved (typically an unloaded chunk).
 * Call on the server thread with deterministic component/node order, and observed positions
 * including removed nodes. This method never loads chunks or invents deletion on unload.
 */
public final class PhysicalNetworkReconciler<N> {
    public record Component<N>(UUID owner, String initialName, List<N> nodes) {
        public Component { nodes = List.copyOf(nodes); if (nodes.isEmpty()) throw new IllegalArgumentException("Empty component"); }
    }
    private final NetworkDirectory<N> directory;
    private final String kind;
    public PhysicalNetworkReconciler(NetworkDirectory<N> directory, String kind) {
        this.directory = Objects.requireNonNull(directory); this.kind = Objects.requireNonNull(kind);
    }
    public Map<N,UUID> reconcile(List<Component<N>> components, Set<N> observed) {
        // Components are disjoint. Index each observed position once, then visit each
        // stored network once. Unobserved positions can still connect visible fragments.
        var componentAt = new HashMap<N, Component<N>>();
        for (var part : components) {
            for (N node : part.nodes()) {
                if (!observed.contains(node)) throw new IllegalArgumentException("Components must be observed");
                if (componentAt.putIfAbsent(node, part) != null)
                    throw new IllegalArgumentException("Node in multiple physical components");
            }
        }

        var candidates = new IdentityHashMap<Component<N>, List<ManagedNetwork<N>>>();
        var partial = new HashSet<ManagedNetwork<N>>();
        var obsolete = new ArrayList<N>();
        for (var network : directory.entries()) {
            if (!network.kind().equals(kind)) continue;
            for (N node : network.nodes()) {
                var part = componentAt.get(node);
                directory.setLoaded(node, part != null);
                if (!observed.contains(node)) {
                    partial.add(network);
                } else if (part == null || !Objects.equals(part.owner(), network.owner())) {
                    obsolete.add(node);
                } else {
                    var matches = candidates.computeIfAbsent(part, ignored -> new ArrayList<>(1));
                    // A network is processed contiguously even when its nodes span components.
                    if (matches.isEmpty() || matches.get(matches.size() - 1) != network) matches.add(network);
                }
            }
            obsolete.forEach(network::removeNode);
            obsolete.clear();
            if (network.nodes().isEmpty()) directory.remove(network.id());
        }

        var assigned = new HashSet<ManagedNetwork<N>>();
        var merged = new IdentityHashMap<ManagedNetwork<N>, ManagedNetwork<N>>();
        var result = new LinkedHashMap<N, UUID>();
        for (var part : components) {
            var matches = candidates.get(part);
            if (matches == null) matches = List.of();
            // An earlier component may already have joined two of these networks.
            if (!merged.isEmpty() && !matches.isEmpty()) {
                var unique = new LinkedHashSet<ManagedNetwork<N>>();
                for (var n : matches) unique.add(merged.getOrDefault(n, n));
                matches = new ArrayList<>(unique);
            }
            if (matches.size() > 1) {
                matches.sort(Comparator.<ManagedNetwork<N>>comparingInt(n -> {
                    N anchor = n.anchor().orElse(null);
                    if (Objects.equals(part.nodes().get(0), anchor)) return 0;
                    return componentAt.get(anchor) == part ? 1 : 2;
                }).thenComparing(n -> n.id().toString()));
            }
            ManagedNetwork<N> target = null;
            for (var match : matches) {
                if (assigned.contains(match)) {
                    // Keep the established assignment if an unloaded bridge may connect it.
                    if (partial.contains(match)) { target = match; break; }
                } else if (target == null) target = match;
            }
            if (target == null) {
                var prior = matches.isEmpty() ? null : matches.get(0);
                target = new ManagedNetwork<>(UUID.randomUUID(), kind,
                        prior == null ? part.initialName() : prior.name(), part.owner());
                if (prior != null) prior.copyPolicyTo(target);
                directory.put(target);
            }
            for (var candidate : matches) {
                if (candidate == target) continue;
                if (!assigned.contains(candidate)) {
                    directory.merge(target.id(), candidate.id());
                    if (partial.remove(candidate)) partial.add(target);
                    merged.put(candidate, target);
                } else {
                    part.nodes().forEach(candidate::removeNode);
                }
            }
            for (N node : part.nodes()) {
                target.addNode(node);
                directory.setLoaded(node, true);
                result.put(node, target.id());
            }
            assigned.add(target);
        }
        return Map.copyOf(result);
    }
}
