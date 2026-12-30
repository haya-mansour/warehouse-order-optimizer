package com.hayamansour.warehouse.algorithm;

import com.hayamansour.warehouse.domain.WarehouseOrder;
import com.hayamansour.warehouse.domain.ScheduledOrder;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

class ExactSchedulerTest {

    private final ExactScheduler scheduler =
        new ExactScheduler();

    @Test
    void shouldFindBetterSolutionThanEdd() {

        List<WarehouseOrder> orders = List.of(
            new WarehouseOrder("A", 8, 5, 1),
            new WarehouseOrder("B", 2, 6, 10)
        );

        List<ScheduledOrder> result =
            scheduler.schedule(orders);

        assertEquals("B", result.get(0).order().id());
        assertEquals("A", result.get(1).order().id());

        long exactPenalty = totalPenalty(result);

        long eddPenalty = totalPenalty(
            new EddScheduler().schedule(orders)
        );

        assertEquals(5L, exactPenalty);
        assertEquals(43L, eddPenalty);

        assertTrue(exactPenalty < eddPenalty);
    }

    @Test
    void shouldFindZeroPenaltyWhenPossible() {

        List<WarehouseOrder> orders = List.of(
            new WarehouseOrder("A", 20, 90, 1),
            new WarehouseOrder("B", 10, 20, 3),
            new WarehouseOrder("C", 15, 40, 2),
            new WarehouseOrder("D", 5, 120, 1)
        );

        assertEquals(
            0L,
            totalPenalty(scheduler.schedule(orders))
        );
    }

    @Test
    void shouldHandleEmptyOrders() {

        assertTrue(
            scheduler.schedule(List.of()).isEmpty()
        );
    }

    @Test
    void shouldRejectMoreThanTwentyOrders() {

        List<WarehouseOrder> orders =
            IntStream.range(0, 21)
                .mapToObj(i ->
                    new WarehouseOrder("O" + i, 5, 30, 1)
                )
                .toList();

        assertThrows(
            IllegalArgumentException.class,
            () -> scheduler.schedule(orders)
        );
    }

    @Test
    void shouldMatchBruteForceOnSmallInstances() {

        Random random = new Random(42);

        for (int scenario = 0; scenario < 10; scenario++) {

            List<WarehouseOrder> orders = new ArrayList<>();

            for (int i = 0; i < 6; i++) {

                orders.add(new WarehouseOrder(
                    "O" + i,
                    1 + random.nextInt(10),
                    random.nextInt(30),
                    1 + random.nextInt(5)
                ));
            }

            long expected = bruteForce(
                orders,
                new boolean[orders.size()],
                0,
                0L,
                0L
            );

            long actual = totalPenalty(
                scheduler.schedule(orders)
            );

            assertEquals(
                expected,
                actual,
                "Scenario " + scenario
            );
        }
    }

    private long totalPenalty(
        List<ScheduledOrder> schedule
    ) {

        return schedule.stream()
            .mapToLong(ScheduledOrder::weightedTardiness)
            .sum();
    }

    private long bruteForce(
        List<WarehouseOrder> orders,
        boolean[] used,
        int depth,
        long elapsed,
        long cost
    ) {

        if (depth == orders.size()) {
            return cost;
        }

        long best = Long.MAX_VALUE;

        for (int i = 0; i < orders.size(); i++) {

            if (used[i]) {
                continue;
            }

            WarehouseOrder order = orders.get(i);

            long completion =
                elapsed + order.processingMinutes();

            long tardiness = Math.max(
                0L,
                completion - order.dueInMinutes()
            );

            long nextCost =
                cost + tardiness * order.priorityWeight();

            used[i] = true;

            best = Math.min(
                best,
                bruteForce(
                    orders,
                    used,
                    depth + 1,
                    completion,
                    nextCost
                )
            );

            used[i] = false;
        }

        return best;
    }
}
