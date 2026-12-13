package com.zeromods.core.energy;

import java.util.Arrays;

public final class EnergyDistributionTest {
    public static void main(String[] args) {
        checkAllocation(4, new int[]{10, 10, 10}, 2, 1, 1);
        checkAllocation(2, new int[]{-2, 1, 1, 1}, 0, 1, 1, 0);
        checkAllocation(5, new int[]{1, 3, 4}, 1, 2, 2);
        checkAllocation(Long.MAX_VALUE, new int[]{0, -3, 2}, 0, 0, 2);
        checkAllocation(-1, new int[]{1, 2}, 0, 0);
        checkAllocation(0, new int[0]);

        // These products exceed the signed long range. The largest capacities tie.
        int max = Integer.MAX_VALUE;
        checkAllocation(3L * max - 1, new int[]{max, max, max, 1}, max, max - 1, max - 1, 1);

        // An index and a remainder can require more than 63 bits together.
        int[] large = new int[65_537];
        Arrays.fill(large, max);
        large[large.length - 1]--;
        int[] result = ProportionalEnergyAllocator.allocate(2, large);
        require(result[0] == 1 && result[1] == 1 && Arrays.stream(result).sum() == 2,
                "wide remainder ties must favor earlier indices");

        int[] sent = new int[3];
        int cursor = -1;
        for (int step = 0; step < 6; step++) {
            var progress = FairEnergyDistributor.distribute(1, new int[]{2, 2, 2}, cursor,
                    (index, offer) -> { sent[index] += offer; return offer; });
            require(progress.transferred() == 1, "one unit delivered");
            cursor = progress.nextIndex();
        }
        require(Arrays.equals(sent, new int[]{2, 2, 2}) && cursor == 2, "rotating remainder");

        int[] limits = {0, 4, 5, 3};
        var partial = FairEnergyDistributor.distribute(9, limits, 1,
                (index, offer) -> index == 1 ? 0 : index == 2 ? offer : Math.min(1, offer));
        require(partial.transferred() == 7, "redistribution and pooled retry respect limits");
        require(Arrays.equals(limits, new int[]{0, 4, 5, 3}), "limits are read-only");

        var pooled = FairEnergyDistributor.distribute(3, new int[]{8, 8, 8}, 1,
                (index, offer) -> offer >= 3 ? offer : 0);
        require(pooled.transferred() == 3 && pooled.nextIndex() == 2, "native minimum packet size");

        var declined = FairEnergyDistributor.distribute(1, new int[]{5, 5, 5}, 0,
                (index, offer) -> index == 2 ? Integer.MAX_VALUE : -1);
        require(declined.transferred() == 1 && declined.nextIndex() == 0,
                "skipped recipients stay eligible and replies are clamped");

        var even = FairEnergyDistributor.distributeEqually(12, 3, 1, (index, offer) -> offer);
        require(even.transferred() == 12 && even.nextIndex() == 2, "rotate after even division");
        var refusal = FairEnergyDistributor.distributeEqually(3, 2, -1, (index, offer) -> 0);
        require(refusal.transferred() == 0 && refusal.nextIndex() == -1, "idle cursor");
        var retry = FairEnergyDistributor.distributeEqually(1, 4, 3, (index, offer) -> index == 0 ? offer : 0);
        require(retry.transferred() == 1 && retry.nextIndex() == 1, "retry after full first receiver");

        var overflow = FairEnergyDistributor.distribute(Long.MAX_VALUE, new int[]{max, max, max}, 1,
                (index, offer) -> offer);
        require(overflow.transferred() == 3L * max, "aggregate must not wrap");
    }

    private static void checkAllocation(long amount, int[] capacities, int... expected) {
        int[] before = capacities.clone();
        int[] actual = ProportionalEnergyAllocator.allocate(amount, capacities);
        require(Arrays.equals(expected, actual), "unexpected allocation " + Arrays.toString(actual));
        require(Arrays.equals(before, capacities), "capacities are read-only");
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
