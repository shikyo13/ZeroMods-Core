package com.zeromods.core.energy;

import java.util.function.IntBinaryOperator;

/** Fair delivery from a shared pool, with optional per-recipient cycle limits. */
public final class FairEnergyDistributor {
    public record Result(long transferred, int nextIndex) {}

    private FairEnergyDistributor() {}

    /** The sender returns only the energy actually accepted by the indexed recipient. */
    public static Result distribute(long available, int[] limits, int cursor, IntBinaryOperator sender) {
        if (limits.length == 0 || available <= 0) return new Result(0, cursor);
        return deliver(available, limits.length, limits.clone(), cursor, sender);
    }

    /**
     * Share one budget without per-recipient limits. Advance the starting recipient
     * after an even split, or resume after the last recipient of a remainder unit.
     * A cycle in which nobody accepts energy leaves the cursor unchanged.
     */
    public static Result distributeEqually(int available, int count, int cursor, IntBinaryOperator sender) {
        if (count < 0) throw new IllegalArgumentException("Negative recipient count");
        if (count == 0 || available <= 0) return new Result(0, cursor);
        return deliver(available, count, null, cursor, sender);
    }

    private static Result deliver(long available, int count, int[] room, int cursor, IntBinaryOperator sender) {
        int start = Math.floorMod(cursor, count);
        int next = room == null ? (start + 1) % count : start;
        int[] accepting = new int[count];
        int active = 0;
        for (int offset = 0, index = start; offset < count; offset++) {
            if (room == null || room[index] > 0) accepting[active++] = index;
            if (++index == count) index = 0;
        }
        if (active == 0) return new Result(0, start);
        long remaining = available;
        while (remaining > 0 && active > 0) {
            long share = remaining / active;
            long remainder = remaining % active;
            long before = remaining;
            int retained = 0;
            for (int slot = 0; slot < active; slot++) {
                int index = accepting[slot];
                long portion = share + (slot < remainder ? 1 : 0);
                int offer = room == null ? (int) portion : (int) Math.min(room[index], portion);
                int sent = send(sender, index, offer);
                if (room != null) room[index] -= sent;
                remaining -= sent;
                if (sent > 0 && slot < remainder) next = index + 1 == count ? 0 : index + 1;

                // Compact in cursor order. A zero offer leaves the recipient eligible.
                if (sent == offer && (room == null || room[index] > 0)) accepting[retained++] = index;
            }
            if (remaining == before && retained == active) break;
            active = retained;
        }

        // Some adapters accept only whole native units. Retry the pooled remainder once.
        for (int offset = 0, index = start; remaining > 0 && offset < count; offset++) {
            int offer = room == null ? (int) remaining : (int) Math.min(remaining, room[index]);
            int sent = send(sender, index, offer);
            remaining -= sent;
            if (sent > 0) next = index + 1 == count ? 0 : index + 1;
            if (++index == count) index = 0;
        }
        return new Result(available - remaining, room == null && remaining == available ? cursor : next);
    }

    private static int send(IntBinaryOperator sender, int index, int offer) {
        if (offer <= 0) return 0;
        return Math.max(0, Math.min(offer, sender.applyAsInt(index, offer)));
    }
}
