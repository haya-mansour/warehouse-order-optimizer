package com.hayamansour.warehouse.algorithm;

import com.hayamansour.warehouse.domain.WarehouseOrder;
import com.hayamansour.warehouse.domain.ScheduledOrder;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class ExactScheduler {

    private static final int MAX_ORDERS = 20;

    public List<ScheduledOrder> schedule(
        List<WarehouseOrder> orders
    ) {

        int n = orders.size();

        if (n > MAX_ORDERS) {
            throw new IllegalArgumentException(
                "Exact optimization supports at most 20 orders"
            );
        }

        List<WarehouseOrder> jobs = List.copyOf(orders);

        int stateCount = 1 << n;

        long[] duration = new long[stateCount];
        long[] dp = new long[stateCount];
        int[] lastJob = new int[stateCount];

        Arrays.fill(lastJob, -1);

        for (int mask = 1; mask < stateCount; mask++) {

            int firstJob =
                Integer.numberOfTrailingZeros(mask);

            int smallerMask =
                mask ^ (1 << firstJob);

            duration[mask] =
                duration[smallerMask]
                + jobs.get(firstJob).processingMinutes();

            for (int j = 0; j < n; j++) {

                int bit = 1 << j;

                if ((mask & bit) == 0) {
                    continue;
                }

                int previousMask = mask ^ bit;

                WarehouseOrder order = jobs.get(j);

                long tardiness = Math.max(
                    0L,
                    duration[mask] - order.dueInMinutes()
                );

                long penalty = Math.multiplyExact(
                    tardiness,
                    (long) order.priorityWeight()
                );

                long candidateCost = Math.addExact(
                    dp[previousMask],
                    penalty
                );

                if (lastJob[mask] == -1
                    || candidateCost < dp[mask]) {

                    dp[mask] = candidateCost;
                    lastJob[mask] = j;
                }
            }
        }

        List<WarehouseOrder> sequence = new ArrayList<>();

        int mask = stateCount - 1;

        while (mask != 0) {

            int j = lastJob[mask];

            sequence.add(jobs.get(j));

            mask = mask ^ (1 << j);
        }

        Collections.reverse(sequence);

        return new FifoScheduler().schedule(sequence);
    }
}
