package com.zeromods.core.filter;
import java.util.*;
import java.util.function.Predicate;
/** Immutable predicate composition: categories OR, constraints AND, inversion last.
 * Eligibility and exemptions are outside inversion (spectators/owners never become targets).
 */
public final class FilterRule<T> implements Predicate<T> {
    private final Predicate<T> eligible;
    private final Predicate<T>[] categories, constraints;
    private final boolean inverted;
    public FilterRule(Predicate<T> eligible, List<Predicate<T>> categories,
            List<Predicate<T>> constraints, boolean inverted) {
        this.eligible = Objects.requireNonNull(eligible); this.categories = predicates(categories);
        this.constraints = predicates(constraints); this.inverted = inverted;
    }
    @SuppressWarnings("unchecked")
    private static <T> Predicate<T>[] predicates(List<Predicate<T>> source) {
        return List.copyOf(source).toArray(Predicate[]::new);
    }
    public boolean test(T target) {
        if (target == null || !eligible.test(target)) return false;
        for (int i = 0; i < categories.length; i++) {
            if (!categories[i].test(target)) continue;
            for (int j = 0; j < constraints.length; j++) {
                if (!constraints[j].test(target)) return inverted;
            }
            return !inverted;
        }
        return inverted;
    }
    /** Same truth table for adapters that already evaluate Minecraft tags and entity properties. */
    public static boolean result(boolean eligible, boolean categoryMatch, boolean constraintsMatch, boolean inverted) {
        return eligible && (inverted != (categoryMatch && constraintsMatch));
    }
}
