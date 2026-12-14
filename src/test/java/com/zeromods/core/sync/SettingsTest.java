package com.zeromods.core.sync;

import com.zeromods.core.settings.*;
import com.zeromods.core.sync.SettingsEdits.Change;
import com.zeromods.core.sync.SettingsSession.Result;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

public final class SettingsTest {
    private static void require(boolean ok) { if (!ok) throw new AssertionError(); }
    private static void reject(Runnable r) {
        try { r.run(); throw new AssertionError(); } catch (IllegalArgumentException expected) {}
    }
    private static Setting<Integer> count(String id) {
        return new Setting<>(id, Integer.class, 0, "count", "help", n -> n >= 0 && n < 10);
    }
    public static void main(String[] args) {
        var schema = new SettingsSchema();
        schema.register(count("test:limit"));
        reject(() -> schema.register(count("test:limit")));
        var allowed = new HashSet<>(Set.of("owner"));
        var edits = new SettingsSession<String>(schema, allowed::contains);
        var original = edits.snapshot();
        require(edits.apply("owner", 0, "test:limit", 5) == Result.APPLIED);
        require(edits.apply("owner", 0, "test:limit", 4) == Result.STALE);
        require(edits.apply("owner", 1, "test:limit", 10) == Result.INVALID);
        require(edits.apply("owner", 1, "test:limit", "3") == Result.INVALID);
        require(edits.apply("owner", 1, "test:limit", 5) == Result.UNCHANGED);
        require(edits.apply("guest", 1, "test:limit", 5) == Result.DENIED);
        require(original.values().get("test:limit").equals(0));
        var latest = edits.snapshot();
        require(latest.revision() == 1 && latest.values().get("test:limit").equals(5));
        allowed.clear();
        require(edits.reset("owner", 1) == Result.DENIED);
        allowed.add("owner");
        require(edits.reset("owner", 0) == Result.STALE);
        require(edits.reset("owner", 1) == Result.APPLIED);
        require(edits.reset("owner", 2) == Result.UNCHANGED);
        require(edits.snapshot().values().equals(original.values()));
        schema.register(count("test:delay"));
        require(edits.snapshot().values().size() == 2);
        var writes = new AtomicInteger();
        record Key(int index, AtomicInteger writes) implements SettingsEdits.Property<int[], Integer> {
            public Integer read(int[] data) { return data[index]; }
            public boolean accepts(Integer value) { return value != null && value >= 0; }
            public void write(int[] data, Integer value) { writes.incrementAndGet(); data[index] = value; }
        }
        var props = Map.of("a", new Key(0, writes), "b", new Key(1, writes));
        int[] live = {1, 4};
        var change = new Change<>("a", 1, 2);
        var batch = List.of(change, new Change<>("b", 2, 3));
        var atomic = SettingsEdits.apply(live, batch, props, int[]::clone, true);
        require(atomic.conflict() && Arrays.equals(atomic.settings(), live) && atomic.settings() != live);
        reject(() -> SettingsEdits.apply(live, List.of(change, change), props, int[]::clone, true));
        reject(() -> SettingsEdits.apply(live, List.of(change, new Change<>("b", 4, -1)), props, int[]::clone, false));
        require(writes.get() == 0);
        var individual = SettingsEdits.apply(live, batch, props, int[]::clone, false);
        require(individual.conflict() && Arrays.equals(individual.settings(), new int[]{2, 4}));
        require(live[0] == 1 && writes.get() == 1);
    }
}
