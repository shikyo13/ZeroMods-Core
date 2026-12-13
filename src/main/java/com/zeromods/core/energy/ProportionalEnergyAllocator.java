package com.zeromods.core.energy;

import java.math.BigInteger;
import java.util.Arrays;

/** Pure, deterministic proportional allocation with exact integer conservation. */
public final class ProportionalEnergyAllocator {

    private ProportionalEnergyAllocator() {}

    /**
     * Allocates energy in proportion to capacity using the largest-remainder method.
     * Negative capacities are treated as zero and energy is clamped to aggregate capacity.
     */
    public static int[] allocate(long requestedEnergy, int[] capacities) {
        int[] allocation = new int[capacities.length];
        if (requestedEnergy <= 0 || capacities.length == 0) return allocation;

        long totalCapacity = 0;
        int first = capacities[0];
        boolean equal = true;
        for (int capacity : capacities) {
            if (capacity != first) equal = false;
            totalCapacity += Math.max(0, capacity);
        }
        if (totalCapacity == 0) return allocation;

        long energy = Math.min(requestedEnergy, totalCapacity);
        if (energy == totalCapacity) {
            for (int i = 0; i < capacities.length; i++) {
                allocation[i] = Math.max(0, capacities[i]);
            }
            return allocation;
        }

        if (equal) {
            int share = (int) (energy / capacities.length);
            int extra = (int) (energy % capacities.length);
            Arrays.fill(allocation, 0, extra, share + 1);
            Arrays.fill(allocation, extra, allocation.length, share);
            return allocation;
        }

        // A remainder is smaller than totalCapacity. When there is space, use the
        // low bits for the reverse index so equal remainders favor earlier entries.
        int bits = Integer.SIZE - Integer.numberOfLeadingZeros(capacities.length - 1);
        boolean packed = totalCapacity - 1 <= (Long.MAX_VALUE >>> bits);
        long indexMask = (1L << bits) - 1;
        long[] remainders = new long[capacities.length];
        long allocated = 0;
        for (int i = 0; i < capacities.length; i++) {
            int capacity = capacities[i];
            if (capacity <= 0) continue;

            long remainder;
            long product = energy * capacity;
            if (product >= 0 && Math.multiplyHigh(energy, capacity) == 0) {
                allocation[i] = (int) (product / totalCapacity);
                remainder = product % totalCapacity;
            } else {
                BigInteger[] result = BigInteger.valueOf(energy).multiply(BigInteger.valueOf(capacity))
                        .divideAndRemainder(BigInteger.valueOf(totalCapacity));
                allocation[i] = result[0].intValueExact();
                remainder = result[1].longValueExact();
            }
            remainders[i] = packed ? (remainder << bits) | (indexMask - i) : remainder;
            allocated += allocation[i];
        }
        int unitsRemaining = Math.toIntExact(energy - allocated);
        if (unitsRemaining == 0) return allocation;
        if (unitsRemaining == 1) {
            int best = 0;
            for (int i = 1; i < remainders.length; i++) {
                if (remainders[i] > remainders[best]) best = i;
            }
            allocation[best]++;
        } else if (packed) {
            Arrays.sort(remainders);
            for (int i = remainders.length - unitsRemaining; i < remainders.length; i++) {
                int index = (int) (indexMask - (remainders[i] & indexMask));
                allocation[index]++;
            }
        } else {
            awardLargeRemainders(allocation, remainders, unitsRemaining);
        }
        return allocation;
    }

    private static void awardLargeRemainders(int[] allocation, long[] remainders, int unitsRemaining) {
        // Only the cutoff matters. Award exact ties in original index order.
        long[] sorted = remainders.clone();
        Arrays.sort(sorted);
        long cutoff = sorted[sorted.length - unitsRemaining];
        for (int i = 0; i < allocation.length; i++) {
            if (remainders[i] > cutoff) {
                allocation[i]++;
                unitsRemaining--;
            }
        }
        for (int i = 0; unitsRemaining > 0 && i < allocation.length; i++) {
            if (remainders[i] == cutoff) {
                allocation[i]++;
                unitsRemaining--;
            }
        }
        if (unitsRemaining != 0) {
            throw new IllegalStateException("Unable to conserve proportional energy allocation");
        }
    }
}
