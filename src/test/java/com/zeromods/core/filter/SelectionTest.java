package com.zeromods.core.filter;

import java.util.List;
import java.util.UUID;

public final class SelectionTest {
    private static final UUID SELF = new UUID(0, 1);

    private record Subject(boolean spectator, boolean baby, int category) implements EntitySelection.Subject {
        public UUID identity() { return SELF; }
        public boolean living() { return category == EntityCategories.PASSIVE; }
        public boolean scoreboardTag(String id) { return id.equals("entry"); }
        public boolean entityType(String id) { return id.equals("test:sheep"); }
        public boolean itemType(String id) { throw new AssertionError("Redundant lookup"); }
    }
    private static void require(boolean ok) { if (!ok) throw new AssertionError(); }

    public static void main(String[] args) {
        for (boolean inverse : List.of(true, false)) {
            for (boolean spectator : List.of(true, false)) {
                for (boolean baby : List.of(true, false)) {
                    var subject = new Subject(spectator, baby, EntityCategories.PASSIVE);
                    var selection = new EntitySelection(2, EntitySelection.Age.BABY, inverse, true,
                            SELF.toString(), "entry", "test:sheep", "");
                    require(!selection.matches(subject, SELF));
                    require(selection.matches(subject, null) == (!spectator && (inverse != baby)));
                    var rule = new FilterRule<Subject>(s -> !s.spectator(),
                            List.of(s -> false, Subject::living), List.of(Subject::baby), inverse);
                    require(rule.test(subject) == selection.matches(subject, null));
                    require(!rule.test(null));
                }
            }
        }
        var adult = new Subject(false, false, 2);
        var omitted = new EntitySelection(1, EntitySelection.Age.ANY, false, true, "", "", "", "skip");
        var lists = new TargetExceptions();
        require(!omitted.matches(adult, null));
        lists.add(new FilterTarget(FilterTarget.MOB, "test:sheep", ""), false);
        lists.copyFrom(lists);
        require(lists.matches(omitted, adult, null, TargetMatcher.STANDARD));
        require(!lists.matches(omitted, adult, SELF, TargetMatcher.STANDARD));
        lists.add(new FilterTarget(FilterTarget.INDIVIDUAL, SELF.toString(), "A"), true);
        require(!lists.matches(omitted, adult, null, TargetMatcher.STANDARD));
        var directions = new DirectionalRules<String, Integer>();
        directions.set("in", 7);
        require(directions.resolve("out", 2) == 2 && directions.resolve("in", 2) == 7);
        directions.inherit("in");
        require(!directions.has("in") && directions.resolve("in", 3) == 3);
    }
}
