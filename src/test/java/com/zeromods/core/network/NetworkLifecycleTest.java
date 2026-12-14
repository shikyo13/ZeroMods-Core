package com.zeromods.core.network;

import java.util.*;
import com.zeromods.core.network.PhysicalNetworkReconciler.Component;

public final class NetworkLifecycleTest {
    private static final UUID OWNER = new UUID(4, 1), MEMBER = new UUID(4, 2), OTHER = new UUID(5, 1);
    private static final String KIND = "test:rail";
    private static Component<Integer> part(Integer... nodes) {
        return new Component<>(OWNER, "Field", List.of(nodes));
    }
    private static void check(boolean ok) {
        if (!ok) throw new AssertionError();
    }
    private static void reject(Runnable action) {
        try { action.run(); throw new AssertionError("Invalid mutation accepted"); }
        catch (IllegalArgumentException expected) {}
    }
    public static void main(String[] args) {
        var dir = new NetworkDirectory<Integer>();
        var reconcile = new PhysicalNetworkReconciler<>(dir, KIND);
        var all = Set.of(1, 2, 3);
        UUID id = reconcile.reconcile(List.of(part(1, 2, 3)), all).get(1);
        var net = dir.get(id).orElseThrow();
        net.rename("Hill");
        net.addMember(MEMBER);
        net.access(true, false);
        net.property("test:mode", "a");
        check(net.canConfigure(MEMBER) && !net.canConfigure(OTHER) && net.canUse(OTHER));
        check(!net.canUse(null) && !net.canDiscover(null));
        var saved = dir.snapshot();
        reject(() -> dir.restore(List.of(saved.get(0), saved.get(0))));
        reject(() -> reconcile.reconcile(List.of(part(2), part(2)), all));
        reject(() -> reconcile.reconcile(List.of(part(1)), Set.of()));
        check(dir.snapshot().equals(saved));
        dir.restore(saved);
        check(dir.loadedNodes(id).isEmpty() && dir.snapshot().equals(saved));
        var fragments = List.of(part(1), part(3));
        var hidden = reconcile.reconcile(fragments, Set.of(1, 3));
        check(id.equals(hidden.get(3)) && dir.snapshot().equals(saved));
        reject(() -> dir.split(id, UUID.randomUUID(), "Hidden", Set.of(2)));
        check(new HashSet<>(dir.loadedNodes(id)).equals(Set.of(1, 3)));
        var separate = reconcile.reconcile(fragments, all);
        var split = dir.get(separate.get(3)).orElseThrow();
        check(id.equals(separate.get(1)) && !id.equals(split.id()) && split.name().equals("Hill"));
        check(split.canConfigure(MEMBER) && split.canUse(OTHER) && split.property("test:mode").orElseThrow().equals("a"));
        split.addMember(OTHER);
        var joined = reconcile.reconcile(List.of(part(1, 2, 3)), all);
        check(id.equals(joined.get(3)) && !dir.get(id).orElseThrow().canConfigure(OTHER));
        check(dir.get(split.id()).isEmpty() && dir.snapshot().equals(saved));
        var replacement = new Component<Integer>(OTHER, "New", List.of(1));
        var changed = reconcile.reconcile(List.of(replacement, part(2, 3)), all);
        check(!id.equals(changed.get(1)) && id.equals(changed.get(2)));
        check(dir.get(id).orElseThrow().anchor().orElseThrow() == 1);
        check(!dir.get(changed.get(1)).orElseThrow().canConfigure(MEMBER));
        reject(() -> dir.merge(id, changed.get(1)));
        check(NetworkTraversal.connected(1, n -> n, n -> List.of(1, 3, 2, n)).equals(List.of(1, 3, 2)));
        dir.clear();
        var initial = reconcile.reconcile(List.of(part(1, 2, 3), part(4, 5)), Set.of(1, 2, 3, 4, 5));
        var combined = reconcile.reconcile(List.of(part(1), part(4, 3), part(5)), Set.of(1, 3, 4, 5));
        check(combined.values().stream().allMatch(initial.get(1)::equals));
        check(dir.snapshot().size() == 1 && dir.snapshot().get(0).nodes().size() == 5);
        check(!dir.loadedNodes(initial.get(1)).contains(2));
        relocate();
    }
    private static final class Node implements NodeIdentities.Node<Integer> {
        private UUID id;
        private final Integer pos;
        Node(int pos, UUID id) { this.pos = pos; this.id = id; }
        public Integer position() { return pos; }
        public UUID identity() { return id; }
        public void identity(UUID value) { id = value; }
        public UUID owner() { return OWNER; }
        public boolean replacement() { return false; }
    }
    private static void relocate() {
        var dir = new NetworkDirectory<Integer>();
        var net = new ManagedNetwork<Integer>(UUID.randomUUID(), KIND, "Move", OWNER);
        net.addNode(1); net.addNode(2); dir.put(net);
        var ids = new HashMap<>(Map.of(1, OWNER, 2, MEMBER));
        var store = new NodeIdentities.Store<Integer>() {
            public Map<Integer, UUID> read(ManagedNetwork<Integer> n) { return Map.copyOf(ids); }
            public void write(ManagedNetwork<Integer> n, Map<Integer, UUID> data) {
                ids.clear(); ids.putAll(data);
            }
        };
        Node copy = new Node(4, OWNER);
        NodeIdentities.reconcile(dir, List.of(copy, new Node(1, OWNER), new Node(3, MEMBER)), store);
        check(!copy.identity().equals(OWNER) && ids.equals(Map.of(1, OWNER, 3, MEMBER)));
        check(net.nodes().equals(Set.of(1, 3)));
        NodeIdentities.reconcile(dir, List.of(new Node(3, OWNER), new Node(1, MEMBER)), store);
        check(ids.equals(Map.of(1, MEMBER, 3, OWNER)) && net.anchor().orElseThrow() == 1);
    }
}
